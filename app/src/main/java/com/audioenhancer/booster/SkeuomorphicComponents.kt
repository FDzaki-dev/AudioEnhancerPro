package com.audioenhancer.booster

// Batch 37: rewrite total UI/UX -> iOS Glassmorphism dominan + Midnight-Blue jadi hint
// yang kentara (lihat blok komentar panjang di Theme.kt). Perubahan struktural (bukan
// cuma warna) di file ini: (1) SkeuCard/SkeuTintedCard/SkeuPowerButton sekarang punya
// layer `.background(tokens.specularBrush)` KEDUA di atas base glass -> sheen kaca ala
// iOS di pojok kiri-atas. (2) SkeuSwitch: blend ON 0.35->0.55 (midnight-blue lebih
// dominan saat aktif) + thumb OFF dinaikkan ke campuran putih 45% (bead kaca terang ala
// iOS, bukan abu gelap polos). Nama fungsi/komponen TIDAK diubah (dipanggil dari banyak
// tempat di BoosterScreen.kt) — cukup isi render-nya yang di-rewrite.
//
// Batch 36: SkeuCard/SkeuTintedCard/SkeuPowerButton/SkeuSliderThumb/SkeuSwitch (helpText
// muted color, thumb OFF color) sekarang baca warna/brush/elevation lewat
// `LocalSkeuTokens.current` (Theme.kt), BUKAN lagi val top-level Glass*/TextMuted
// hardcoded — supaya 1 kode komponen jalan dinamis buat 2 sistem desain (AMOLED Glass
// existing + Radical Literal Skeuomorphism baru), dipilih via switch baru di Settings.
// Detail lengkap token per-tema: lihat blok "BATCH 36" di Theme.kt.
//
// Batch 35: TextMuted (Theme.kt, didefinisikan sejak Batch 34 tapi 0 pemanggil —
// technical debt) sekarang BENERAN dipakai — guide §16 hierarki tipografi (Display>
// Title>Section>Body>Secondary>Caption), helpText slider ini caption-tier (bukan
// Secondary/onSurfaceVariant lagi).
//
// Batch 34: KOREKSI dari Batch 33 (user salah upload acuan sebelumnya, guide yang
// benar: compose-amoled-hybrid-glass-final.md — "Premium AMOLED Hybrid Glassmorphism +
// Subtle Midnight Blue + Micro-Skeuomorphism"). Token warna diganti total ke nama
// persis guide baru (GlassBase/GlassElevated/GlassPressed, ganti GlassSurface* Batch
// 33) — lihat Theme.kt Batch 34 buat daftar lengkap. Perubahan filosofi kunci vs
// Batch 33:
// 1. Glass adalah MATERIAL UTAMA. Skeuomorphism turun jadi "micro" — HANYA buat
//    interaksi fisik (button/switch/slider/knob). Kartu struktural (SkeuCard/
//    SkeuTintedCard) "glass surfaces first, not physical objects" (guide §14) —
//    TIDAK BOLEH strong bevel/heavy shadow/thick border/bright glow.
// 2. Slider knob TIDAK BOLEH lagi "metallic realism" (radial gradient putih->accent
//    ala dial logam) — guide §13 eksplisit melarang, diganti radial gradient
//    accent-tinted glass (GlassHighlight/GlassElevated based, bukan Color.White sheen).
//
// Prinsip guide yang dipakai:
// 1. Tactile Depth via bevel gradient + border highlight/shadow (Modifier.background
//    Brush + border), BUKAN dual drawBehind shadow-layer manual.
// 2. Micro-interaction "klik fisik": Modifier.scale + Modifier.shadow(elevation)
//    animateDpAsState/animateFloatAsState — standar Compose, bukan Paint hack.
// 3. Realisme tactile HANYA di komponen fisik (power button, slider knob) — kartu
//    struktural (SkeuCard/SkeuTintedCard) glass murni, restrained (guide §14).
// 4. Glow (§18) HANYA buat state aktif/selected/focused, alpha direstrain — bukan
//    material, bukan Color.White.

import androidx.compose.foundation.layout.size
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.SideEffect
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.Icons
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.DrawResult
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as GfxCanvas
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChangeIgnoreConsumed
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** `LocalIndication` non-null (bukan `provides null`), jadi ripple dimatikan lewat indication no-op ini. Batch 286
 *  (compose-bom 2024.09.00 / foundation 1.7): `Indication.rememberUpdatedInstance` + `IndicationInstance` deprecated ->
 *  diganti `IndicationNodeFactory` dengan node kosong. Satu node BARU per `create` karena `Modifier.Node` hanya boleh
 *  terpasang pada satu modifier. Dipertahankan dari struktur lama — murni utilitas UI generik. */
internal object NoRippleIndication : IndicationNodeFactory {
    private class NoRippleNode : Modifier.Node()

    override fun create(interactionSource: InteractionSource): DelegatableNode = NoRippleNode()

    // Kontrak IndicationNodeFactory: equals/hashCode stabil supaya modifier tak dibuat ulang tiap rekomposisi.
    override fun hashCode(): Int = -1

    override fun equals(other: Any?): Boolean = other === this
}

/** Batch 47: falloff di-ubah dari 2-stop hard cutoff (`[color, Transparent]`) ke
 *  4-stop halus — user lapor efeknya "kebaca bocor" bukan "menyala ambient". Hard
 *  cutoff bikin tepi glow terasa seperti warna solid yang terpotong tiba-tiba;
 *  4-stop mensimulasikan falloff cahaya beneran (cepat redup di 35%, landai
 *  sampai transparan di 100%) — masih pakai `Brush.radialGradient` native (BUKAN
 *  `BlurMaskFilter`, preseden Batch 14/32), cuma stop-nya lebih banyak. Berlaku
 *  GLOBAL ke semua pemakai (`SkeuPowerButton`, `SkeuSwitch`, preset chip
 *  `BoosterScreen.kt`), semua varian — bukan cuma Neumorphism. */
internal fun Modifier.skeuGlow(color: Color, spread: Dp = 12.dp): Modifier = this.drawBehind {
    val glowRadius = ((size.minDimension / 2f) + spread.toPx()).coerceAtLeast(1f)
    drawCircle(
        brush = Brush.radialGradient(
            0.00f to color.copy(alpha = color.alpha * 0.90f),
            0.35f to color.copy(alpha = color.alpha * 0.55f),
            0.70f to color.copy(alpha = color.alpha * 0.18f),
            1.00f to Color.Transparent,
            center = center,
            radius = glowRadius
        ),
        radius = glowRadius,
        center = center
    )
}

/** Batch 52: DIROMBAK dari native `Modifier.shadow(ambientColor=,spotColor=)`
 *  (Batch 47) ke shape-outline concentric-fade manual — `DrawScope.drawPath`
 *  + `translate` POLOS (operasi Canvas paling dasar, BUKAN `Paint.setShadowLayer`/
 *  `BlurMaskFilter`/`RenderEffect` — preseden Batch 14/32 soal custom
 *  Paint-shadow-hack TETAP dihormati, 0 native Canvas/Paint interop di sini).
 *  [Batch 54: draf awal Batch 52 pakai `drawOutline` — TERNYATA gak eksis di
 *  Compose UI graphics, CI gagal compile "Unresolved reference" (3 titik).
 *  Diganti `drawPath` (primitive DrawScope asli, `Outline` dikonversi ke
 *  `Path` manual via `Outline.Rectangle`/`Rounded`/`Generic` — sealed class,
 *  exhaustive `when` tanpa `else` sengaja dipertahankan biar compiler
 *  ngasih tau kalau ada varian baru nanti). Komentar di bawah TETAP akurat
 *  soal ALASAN/strategi (concentric-fade, falloff, invert) — cuma nama API
 *  primitive-nya yang beda.]
 *  Alasan ganti dari native shadow: user lapor 2x (Batch 47 DAN sekarang,
 *  screenshot device asli) kesan "extruded & pressed" masih kurang kerasa.
 *  Root cause didokumentasikan project ini sejak Batch 14: shadow native
 *  Android (`Modifier.shadow`, termasuk `ambientColor`/`spotColor`) DIBATASI
 *  alpha keras oleh sistem (tuned buat Material Design default, bukan
 *  neumorphism tebal) + warna custom cuma jalan di API 28+ (di bawah itu
 *  SENYAP diabaikan, balik ke shadow hitam default tipis tanpa warning). Fix:
 *  gambar ULANG siluet bentuk kartu (`shape.createOutline` -> `Path`)
 *  berkali-kali (`ShadowSteps`), makin jauh & makin transparan tiap step ke
 *  arah diagonal — mensimulasikan falloff blur TANPA `BlurMaskFilter`/
 *  `Modifier.blur()` (yang API-gated 31+) — hasil IDENTIK di semua API level
 *  dari `minSdk 24`, 0 fallback/gating. `invert=true` (dipakai
 *  `SkeuSliderTrack`/`SkeuSwitch`, elemen "tertekan") balik arah gelap/terang
 *  (gelap kiri-atas/terang kanan-bawah, kebalikan raised) — dikombinasi
 *  `.clip(shape)` yang SUDAH ada di caller, bleed otomatis terpotong ke
 *  DALAM bentuk = kebaca cekung, bukan bocor keluar kayak raised. `steps`
 *  dikecilkan (3) buat elemen kecil (track/switch) — hemat draw call, beda
 *  kebutuhan detail dari kartu besar (5). */
private const val ShadowSteps = 6

@Composable
private fun BoxScope.SkeuDualDirectionalShadow(
    tokens: SkeuTokens,
    shape: Shape,
    depth: Dp,
    invert: Boolean = false,
    steps: Int = ShadowSteps
) {
    if (tokens.shadowLightTint == Color.Transparent) return
    val topLeftTint = if (invert) tokens.shadowDarkTint else tokens.shadowLightTint
    val bottomRightTint = if (invert) tokens.shadowLightTint else tokens.shadowDarkTint
    Box(
        Modifier
            .matchParentSize()
            .drawBehind {
                // Batch 54 (fix urgent): `drawOutline` TERNYATA gak eksis di
                // Compose UI graphics (Unresolved reference, CI build gagal —
                // log_fail run105 debug+release, 3 titik). Perbaikan: `Outline`
                // dikonversi ke `Path` (`addRect`/`addRoundRect`/langsung pakai
                // `outline.path` buat `Outline.Generic` — CircleShape.
                // createOutline() balikin `Outline.Generic`, RoundedCornerShape
                // balikin `Outline.Rounded`) SEKALI di luar loop (bukan per-step,
                // hemat alokasi), lalu gambar pakai `drawPath` — primitive
                // DrawScope asli yang beneran ada (dipastikan sebelum dikirim,
                // lihat PROJECT_STATE.md Batch 54 utk cara verifikasi).
                val outline = shape.createOutline(size, layoutDirection, this)
                val path = when (outline) {
                    is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
                    is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
                    is Outline.Generic -> outline.path
                }
                // Batch 56 (diminta user, "push lebih dalam lagi"): multiplier
                // 1.15f -> 1.6f — bleed shadow lebih jauh dari tepi bentuk,
                // depth/kontras lebih kerasa tanpa ubah struktur teknik.
                val maxSpread = depth.toPx() * 1.6f
                for (step in steps downTo 1) {
                    val t = step / steps.toFloat()
                    val spread = maxSpread * t
                    // Alpha makin KECIL makin jauh dari bentuk asli (t besar =
                    // spread besar = paling jauh = paling transparan; t kecil =
                    // dekat bentuk = paling pekat) — falloff landai simulasi
                    // blur, BUKAN hard-edge cutoff (pola sama `skeuGlow`).
                    val alphaMultiplier = 1f - t
                    translate(left = spread, top = spread) {
                        drawPath(
                            path = path,
                            color = bottomRightTint.copy(alpha = bottomRightTint.alpha * alphaMultiplier)
                        )
                    }
                    translate(left = -spread, top = -spread) {
                        drawPath(
                            path = path,
                            color = topLeftTint.copy(alpha = topLeftTint.alpha * alphaMultiplier)
                        )
                    }
                }
            }
    )
}

// =====================================================================================
// Batch 180-187 — MESIN KEDALAMAN FISIK (timbul + cekung), aktif saat
// `LocalSkeuTokens.current.depth != null`. B180-B186: hanya Old Money; B187: SEMUA 6 tema mengisi
// `depth` (profil per tema di Theme.kt; bentuk sudut lewat `DepthStyle.corner`). Cabang
// `depth == null` (kode lama) tetap ada sebagai fallback token tanpa profil.
//
// Kenapa B179 "nyaru": sorot gading alpha 2% + bayangan alpha 32% SEHUE dgn latar, permukaan
// kartu cuma +-3 level dari latar → kedalaman nyaris tak terbaca. Mesin ini memakai 3 sumber
// kedalaman yang terbaca: (1) LUMINANSI — permukaan pelat lebih terang dari latar, lantai sumur
// jauh lebih gelap; (2) bevel FACET per-sisi menurut arah cahaya (sisi menghadap cahaya = sorot
// gading, sisi membelakangi = hitam hangat, bukan gradien miring palsu); (3) bayangan jatuh
// Gaussian beneran 3 lapis (kontak / tengah / ambient) + grain halus agar permukaan bukan datar.
//
// CATATAN Batch 387 (Fase 6b): bayangan Gaussian + template 9-slice (butir 3 di atas dan poin 1-2 di bawah) sudah DIBUANG;
// kartu/tombol/switch memakai mesin relief. Sisa blok ini = riwayat desain, bukan kode aktif.
//
// OPTIMASI BEBAN PROSESOR (Batch 184, request user "efek jangan membebani prosesor device"):
//  1. Blur Gaussian di-render di bitmap PERANGKAT LUNAK (`Canvas(ImageBitmap)` + `BlurMaskFilter`;
//     BUKAN canvas hardware = alasan larangan B14/B32) — dan untuk kartu besar HANYA SEKALI:
//     satu template 9-slice kecil dipakai bersama SEMUA kartu (8 `drawImage` irisan, bagian tengah
//     meregang), jadi 0 render blur per kartu & 0 render ulang saat ukuran kartu berubah. Hanya
//     elemen kecil/pendek (< 2x zona sudut template) memakai bitmap per-ukuran.
//  2. Semua bitmap lewat cache GLOBAL ber-batas (`DepthBitmapStore`, LRU 48 entri): elemen berukuran
//     sama (kotak ikon, knob, thumb) berbagi 1 bitmap; memori terbatas.
//  3. Lambda gambar memakai `depthDraw` (kunci `remember`) → identitas lambda STABIL antar
//     rekomposisi, sehingga `drawWithCache` TIDAK dibangun ulang & tidak di-invalidate tiap
//     rekomposisi (mis. saat drag slider yang merekomposisi seluruh layar).
//  4. Permukaan pelat (gradien + kilau + peredupan) di-bake ke 1 tekstur 48x48 bersama →
//     1 `drawImage` menggantikan 4 pengisian gradien layar penuh per kartu.
//  5. Tak ada alokasi di lambda gambar (Path/Brush dibangun di blok cache, bukan per frame).
// =====================================================================================

private const val DepthSqrt2 = 1.4142135f

/** Bagian dekorasi pelat yang digambar: [face] permukaan ter-bake, [grain] butiran, [frame] alur
 *  ukir; [front] = digambar DI ATAS konten (overlay dialog), bukan di belakang. [ornament] (Batch 348) = ornamen
 *  kartu `DepthStyle.ornament`; hanya pelat kartu (kunci/tab dan dialog tidak). */
private class DepthParts(
    val face: Boolean,
    val grain: Boolean,
    val frame: Boolean,
    val front: Boolean,
    val ornament: Boolean = false,
    // Batch 368: false = tanpa bevel facet mesin lama (kartu yang sudah memakai mesin relief tidak boleh mencampur dua mesin).
    val bevel: Boolean = true
)

private val DepthPartsPlate = DepthParts(face = true, grain = true, frame = true, front = false, ornament = true)
/** Batch 368 (Fase 2 relief): kartu memakai permukaan + bibir + ekstrusi mesin relief, TANPA permukaan/bevel mesin lama.
 *  Batch 386 (Fase 6, keputusan user 19 Des 2026): butiran, alur ukir, dan ornamen tema berornamen DIPERTAHANKAN di atas relief; ketiganya
 *  dipanggang SEKALI ke satu bitmap per ukuran kartu (`DepthStoreKey` kind 5), jadi per frame cukup 1 `drawImage`. */
private val DepthPartsRelief = DepthParts(face = false, grain = true, frame = true, front = false, ornament = true, bevel = false)

/** Batch 389: unsur kecil/non-persegi (pil, tombol ikon, knob daya, palung tab) = butiran saja. Alur ukir tema bersudut potong (segi-8)
 *  tak cocok dgn bentuk bundar, dan ornamen kartu sudah otomatis dilewati di bawah 150 x 64 dp. Butiran = 1 `drawRect` ber-shader di fase gambar. */
private val DepthPartsGrain = DepthParts(face = false, grain = true, frame = false, front = false, ornament = false, bevel = false)
/** Batch 386: dekorasi kartu di atas ini (piksel) tak dipanggang (jatuh ke gambar langsung, seperti `RELIEF_MAX_BITMAP_PIXELS`). */
// Batch 388: 1,2 -> 3 juta piksel supaya bottom sheet besar ikut dipanggang sekali (cache global tetap dibatasi 32 MB).
private const val DEPTH_DECOR_MAX_PIXELS = 3_000_000L

private fun Outline.toDepthPath(): Path {
    val o = this
    return when (o) {
        is Outline.Rectangle -> Path().apply { addRect(o.rect) }
        is Outline.Rounded -> Path().apply { addRoundRect(o.roundRect) }
        is Outline.Generic -> o.path
    }
}

/** Kunci cache global. [kind]: 4 permukaan pelat ter-bake, 5 dekorasi kartu relief ter-bake (butiran + ornamen + alur ukir).
 *  Batch 387: kind 1-3 (bayangan Gaussian pelat/per-ukuran/sumur) dibuang bersama mesin bayangan lama. */
private data class DepthStoreKey(
    val kind: Int,
    val w: Int,
    val h: Int,
    val density: Float,
    val shape: Shape?,
    val style: DepthStyle?,
    val extra: Any?
)

/** Cache GLOBAL bitmap efek (LRU, maks 192 entri DAN 32 MB; Batch 386: batas byte karena dekorasi kartu ikut dipanggang; Batch 389: 96 -> 192 karena kunci/pil kecil ikut): dibagi lintas elemen
 *  berukuran sama & lintas rekomposisi; memori terbatas. Hanya dipakai dari thread UI (blok cache gambar), tetap disinkronkan. */
private object DepthBitmapStore {
    private const val MAX_ENTRIES = 192
    private const val MAX_BYTES = 32L * 1024L * 1024L
    private const val BYTES_PER_PIXEL = 4L
    private val map = LinkedHashMap<Any, ImageBitmap>(128, 0.75f, true)

    /** Batch 481: hanya membuang referensi cache (tanpa `recycle`): bitmap yang masih dipakai cache gambar komposisi tetap sah. */
    fun clear() = synchronized(map) { map.clear() }

    fun get(key: Any, build: () -> ImageBitmap): ImageBitmap = synchronized(map) {
        val hit = map[key]
        if (hit != null) {
            hit
        } else {
            val fresh = build()
            map[key] = fresh
            var total = 0L
            for (image in map.values) total += image.width.toLong() * image.height.toLong() * BYTES_PER_PIXEL
            val iterator = map.entries.iterator()
            while ((map.size > MAX_ENTRIES || total > MAX_BYTES) && map.size > 1 && iterator.hasNext()) {
                val eldest = iterator.next()
                total -= eldest.value.width.toLong() * eldest.value.height.toLong() * BYTES_PER_PIXEL
                iterator.remove()
            }
            fresh
        }
    }
}

/** Batch 481: lepas cache dekorasi saat UI tak terlihat (proses tetap hidup lama karena service foreground). */
internal fun clearDepthBitmapCache() = DepthBitmapStore.clear()

/** Batch 190: pembungkus blok `drawWithCache` yang `equals`-nya = kesamaan KUNCI. `drawWithCache` (Compose UI 1.6)
 *  adalah `ModifierNodeElement` ber-`equals` pada lambda-nya, jadi rantai modifier yang diulang saat rekomposisi
 *  dgn kunci sama dianggap SAMA → node tak di-update & cache gambar tak di-invalidate. Ini menggantikan
 *  `composed { remember(keys) }` (B184-B186): `composed` TIDAK bisa di-skip, dimaterialisasi ulang di SETIAP
 *  rekomposisi parent (puluhan modifier depth per tab Kontrol, tiap tick drag slider & saat ganti tab/buka kartu EQ)
 *  dan sumber slot bentrok `ClassCastException` B185. Kunci = SEMUA parameter yang dipakai blok (aturan lama sama). */
private class DepthDrawBlock(
    private val keys: List<Any?>,
    private val block: CacheDrawScope.() -> DrawResult
) : (CacheDrawScope) -> DrawResult {
    override fun invoke(scope: CacheDrawScope): DrawResult = scope.block()

    override fun equals(other: Any?): Boolean = other is DepthDrawBlock && other.keys == keys

    override fun hashCode(): Int = keys.hashCode()
}

/** `drawWithCache` dgn lambda STABIL lewat [DepthDrawBlock] (tanpa `composed`). Kunci PERTAMA selalu [tag] unik per
 *  jenis modifier supaya dua varian berkunci mirip tak pernah dianggap sama. */
private fun Modifier.depthDraw(tag: String, vararg keys: Any?, block: CacheDrawScope.() -> DrawResult): Modifier =
    this.drawWithCache(DepthDrawBlock(listOf(tag, *keys), block))

/** Tekstur butiran (kulit/kertas): tile 128px, derau halus + derau lembut (32px di-upsample
 *  bilinear, wrap → mulus saat di-tile). Deterministik (seed tetap). Putih gading di sisi +,
 *  hitam di sisi - → menggelapkan/menerangi permukaan tipis tanpa menggeser hue. */
private val DepthGrainTile: ImageBitmap by lazy {
    val n = 128
    val m = 32
    val step = n / m
    val rnd = java.util.Random(180L)
    val fine = FloatArray(n * n) { rnd.nextGaussian().toFloat() }
    val low = FloatArray(m * m) { rnd.nextGaussian().toFloat() }
    val px = IntArray(n * n)
    for (y in 0 until n) {
        val fy = y / step.toFloat()
        val y0 = fy.toInt()
        val ty = fy - y0
        for (x in 0 until n) {
            val fx = x / step.toFloat()
            val x0 = fx.toInt()
            val tx = fx - x0
            val a = low[(y0 % m) * m + (x0 % m)]
            val b = low[(y0 % m) * m + ((x0 + 1) % m)]
            val c = low[((y0 + 1) % m) * m + (x0 % m)]
            val d = low[((y0 + 1) % m) * m + ((x0 + 1) % m)]
            val soft = (a * (1f - tx) + b * tx) * (1f - ty) + (c * (1f - tx) + d * tx) * ty
            val v = ((0.65f * fine[y * n + x] + 0.55f * soft) / 2.5f).coerceIn(-1f, 1f)
            val alpha = (abs(v) * 255f).toInt()
            px[y * n + x] = if (v >= 0f) (alpha shl 24) or 0x00F2EADB else (alpha shl 24)
        }
    }
    Bitmap.createBitmap(px, n, n, Bitmap.Config.ARGB_8888).asImageBitmap()
}

private val DepthGrainBrush: Brush by lazy {
    ShaderBrush(ImageShader(DepthGrainTile, TileMode.Repeated, TileMode.Repeated))
}

/** Permukaan pelat ter-bake 48x48 (tak bergantung ukuran kartu, di-skala bilinear): gradien
 *  kiri-atas→kanan-bawah + peredupan lembut ke kanan-bawah + kilau lembut dari sisi cahaya. Menggantikan
 *  4 pengisian gradien layar penuh per kartu dengan 1 `drawImage` (opak). [tint] = geser ke warna status. */
private fun renderDepthFace(style: DepthStyle, tint: Color?): ImageBitmap {
    val n = 48
    val top = (if (tint != null) lerp(style.faceTop, tint, 0.16f) else style.faceTop).toArgb()
    val bottom = (if (tint != null) lerp(style.faceBottom, tint, 0.12f) else style.faceBottom).toArgb()
    val lit = (if (tint != null) lerp(style.rimLight, tint, 0.28f) else style.rimLight).toArgb()
    val shade = style.rimShade.toArgb()
    val px = IntArray(n * n)
    for (y in 0 until n) {
        val v = (y + 0.5f) / n
        for (x in 0 until n) {
            val u = (x + 0.5f) / n
            val t = (u + v) * 0.5f
            val dv = kotlin.math.hypot(u - 0.40f, v - 0.35f).coerceIn(0f, 1f)
            val va = dv * 0.14f
            val ds = (kotlin.math.hypot(u - 0.20f, v - 0.05f) / 0.85f).coerceIn(0f, 1f)
            val sa = (1f - ds) * 0.07f
            var rgb = 0
            for (shift in intArrayOf(16, 8, 0)) {
                val c0 = ((top shr shift) and 255).toFloat()
                val c1 = ((bottom shr shift) and 255).toFloat()
                var c = c0 + (c1 - c0) * t
                c = c * (1f - va) + ((shade shr shift) and 255).toFloat() * va
                c = c * (1f - sa) + ((lit shr shift) and 255).toFloat() * sa
                rgb = rgb or (c.roundToInt().coerceIn(0, 255) shl shift)
            }
            px[y * n + x] = (0xFF shl 24) or rgb
        }
    }
    return Bitmap.createBitmap(px, n, n, Bitmap.Config.ARGB_8888).asImageBitmap()
}

/** Butiran halus di latar layar (dipanggil dari MainActivity untuk tema yang punya profil kedalaman).
 *  Menggambar tekstur yang sama dgn pelat dengan alpha rendah di BELAKANG semua konten.
 *  [alpha] default 0.05 = nilai Old Money B182 (B187: tema lain memakai `DepthStyle.backdropGrain`-nya). */
internal fun Modifier.skeuBackdropGrain(alpha: Float = 0.05f): Modifier = this.drawBehind {
    drawRect(brush = DepthGrainBrush, alpha = alpha)
}

/** Batch 187: bentuk sudut sesuai gaya tema — chamfer (Old Money, Serene) atau membulat (tema lain). */
private fun depthCornerShape(style: DepthStyle, size: Dp): Shape =
    if (style.corner == DepthCorner.ROUND) RoundedCornerShape(size) else CutCornerShape(size)

/** Batch 187: jumlah facet per sudut bulat (90 derajat dibagi rata; 22.5 derajat per facet). */
private const val DepthCornerSteps = 4

private fun depthQuad(x0: Float, y0: Float, x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float): Path =
    Path().apply {
        moveTo(x0, y0)
        lineTo(x1, y1)
        lineTo(x2, y2)
        lineTo(x3, y3)
        close()
    }

/** Batch 187: alur ukir bingkai untuk pelat bersudut bulat (analog [depthOctagon]). */
private fun depthRoundFrame(w: Float, h: Float, inset: Float, r: Float): Path = Path().apply {
    val rr = (r - inset).coerceAtLeast(0f)
    addRoundRect(RoundRect(inset, inset, w - inset, h - inset, rr, rr))
}

/** Batch 187: bevel FACET untuk pelat bersudut bulat radius [r], lebar [b]. 4 sisi lurus + 4 sudut
 *  yang dipecah [DepthCornerSteps] irisan busur; tiap facet diwarnai menurut `dot(normal, arahCahaya)`
 *  PERSIS aturan segi-8 chamfer di `depthPlateSurface` (sisi menghadap cahaya = sorot, membelakangi = gelap). */
private fun depthRoundFacets(
    out: MutableList<Pair<Path, Color>>,
    w: Float,
    h: Float,
    r: Float,
    b: Float,
    lit: Color,
    style: DepthStyle
) {
    fun colorFor(nx: Float, ny: Float): Color {
        val l = nx * style.lightX + ny * style.lightY
        val scaled = min(1f, abs(l) / 0.83f)
        return if (l > 0f) {
            lit.copy(alpha = style.rimLightAlpha * scaled)
        } else {
            style.rimShade.copy(alpha = style.rimShadeAlpha * scaled)
        }
    }
    val bi = (r - b).coerceAtLeast(0f)
    if (w - 2f * r > 0.5f) {
        out.add(Pair(depthQuad(r, 0f, w - r, 0f, w - r, b, r, b), colorFor(0f, -1f)))
        out.add(Pair(depthQuad(r, h, w - r, h, w - r, h - b, r, h - b), colorFor(0f, 1f)))
    }
    if (h - 2f * r > 0.5f) {
        out.add(Pair(depthQuad(w, r, w, h - r, w - b, h - r, w - b, r), colorFor(1f, 0f)))
        out.add(Pair(depthQuad(0f, r, 0f, h - r, b, h - r, b, r), colorFor(-1f, 0f)))
    }
    // Pusat busur & sudut awal (derajat, y ke bawah): kiri-atas 180->270, kanan-atas 270->360,
    // kanan-bawah 0->90, kiri-bawah 90->180.
    val cxs = floatArrayOf(r, w - r, w - r, r)
    val cys = floatArrayOf(r, r, h - r, h - r)
    val starts = floatArrayOf(180f, 270f, 0f, 90f)
    val step = 90f / DepthCornerSteps
    for (i in 0 until 4) {
        val cx = cxs[i]
        val cy = cys[i]
        val outerRect = Rect(cx - r, cy - r, cx + r, cy + r)
        val innerRect = Rect(cx - bi, cy - bi, cx + bi, cy + bi)
        for (s in 0 until DepthCornerSteps) {
            val a0 = starts[i] + s * step
            val mid = Math.toRadians((a0 + step / 2f).toDouble())
            val path = Path().apply {
                arcTo(outerRect, a0, step, true)
                if (bi > 0.05f) {
                    arcTo(innerRect, a0 + step, -step, false)
                } else {
                    lineTo(cx, cy)
                }
                close()
            }
            out.add(Pair(path, colorFor(kotlin.math.cos(mid).toFloat(), kotlin.math.sin(mid).toFloat())))
        }
    }
}

/** Batch 218: radius per-pojok [corners] (dp -> px) diskalakan muat di w x h; urutan kiri-atas, kanan-atas,
 *  kanan-bawah, kiri-bawah. Dipakai pelat kartu (B217) dan knob (B218). */
private fun Density.depthFitCorners(corners: DepthCorners, w: Float, h: Float): FloatArray {
    val raw = floatArrayOf(
        corners.topLeft.toPx(), corners.topRight.toPx(), corners.bottomRight.toPx(), corners.bottomLeft.toPx()
    )
    val fit = min(
        1f,
        min(
            min(w / (raw[0] + raw[1]).coerceAtLeast(1f), w / (raw[3] + raw[2]).coerceAtLeast(1f)),
            min(h / (raw[0] + raw[3]).coerceAtLeast(1f), h / (raw[1] + raw[2]).coerceAtLeast(1f))
        )
    )
    return FloatArray(4) { raw[it] * fit }
}

/** Batch 217: alur ukir bingkai untuk pelat berpojok per-sudut. [radii] = px urut kiri-atas, kanan-atas,
 *  kanan-bawah, kiri-bawah (sudah diskalakan muat). Tiap radius dikurangi [inset] seperti `depthRoundFrame`. */
private fun depthCornerFrame(w: Float, h: Float, inset: Float, radii: FloatArray): Path = Path().apply {
    val tl = (radii[0] - inset).coerceAtLeast(0f)
    val tr = (radii[1] - inset).coerceAtLeast(0f)
    val br = (radii[2] - inset).coerceAtLeast(0f)
    val bl = (radii[3] - inset).coerceAtLeast(0f)
    addRoundRect(
        RoundRect(
            inset, inset, w - inset, h - inset,
            CornerRadius(tl, tl), CornerRadius(tr, tr), CornerRadius(br, br), CornerRadius(bl, bl)
        )
    )
}

/** Batch 217: bevel FACET untuk pelat berpojok per-sudut ([radii] px: kiri-atas, kanan-atas, kanan-bawah,
 *  kiri-bawah), lebar [b]. Aturan warna & pemecahan busur SAMA dgn `depthRoundFacets`; yang beda hanya
 *  pusat/radius tiap busur dan ujung sisi lurus (trapesium bila dua pojok sisi itu tak sama). */
private fun depthCornerFacets(
    out: MutableList<Pair<Path, Color>>,
    w: Float,
    h: Float,
    radii: FloatArray,
    b: Float,
    lit: Color,
    style: DepthStyle
) {
    fun colorFor(nx: Float, ny: Float): Color {
        val l = nx * style.lightX + ny * style.lightY
        val scaled = min(1f, abs(l) / 0.83f)
        return if (l > 0f) {
            lit.copy(alpha = style.rimLightAlpha * scaled)
        } else {
            style.rimShade.copy(alpha = style.rimShadeAlpha * scaled)
        }
    }
    val rTl = radii[0]
    val rTr = radii[1]
    val rBr = radii[2]
    val rBl = radii[3]
    if (w - rTl - rTr > 0.5f) {
        out.add(Pair(depthQuad(rTl, 0f, w - rTr, 0f, w - rTr, b, rTl, b), colorFor(0f, -1f)))
    }
    if (w - rBl - rBr > 0.5f) {
        out.add(Pair(depthQuad(rBl, h, w - rBr, h, w - rBr, h - b, rBl, h - b), colorFor(0f, 1f)))
    }
    if (h - rTr - rBr > 0.5f) {
        out.add(Pair(depthQuad(w, rTr, w, h - rBr, w - b, h - rBr, w - b, rTr), colorFor(1f, 0f)))
    }
    if (h - rTl - rBl > 0.5f) {
        out.add(Pair(depthQuad(0f, rTl, 0f, h - rBl, b, h - rBl, b, rTl), colorFor(-1f, 0f)))
    }
    // Urutan pojok & sudut awal (derajat, y ke bawah) sama dgn depthRoundFacets: kiri-atas 180, kanan-atas 270,
    // kanan-bawah 0, kiri-bawah 90.
    val cxs = floatArrayOf(rTl, w - rTr, w - rBr, rBl)
    val cys = floatArrayOf(rTl, rTr, h - rBr, h - rBl)
    val starts = floatArrayOf(180f, 270f, 0f, 90f)
    val step = 90f / DepthCornerSteps
    for (i in 0 until 4) {
        val r = radii[i]
        if (r <= 0.05f) continue
        val bi = (r - b).coerceAtLeast(0f)
        val cx = cxs[i]
        val cy = cys[i]
        val outerRect = Rect(cx - r, cy - r, cx + r, cy + r)
        val innerRect = Rect(cx - bi, cy - bi, cx + bi, cy + bi)
        for (s in 0 until DepthCornerSteps) {
            val a0 = starts[i] + s * step
            val mid = Math.toRadians((a0 + step / 2f).toDouble())
            val path = Path().apply {
                arcTo(outerRect, a0, step, true)
                if (bi > 0.05f) {
                    arcTo(innerRect, a0 + step, -step, false)
                } else {
                    lineTo(cx, cy)
                }
                close()
            }
            out.add(Pair(path, colorFor(kotlin.math.cos(mid).toFloat(), kotlin.math.sin(mid).toFloat())))
        }
    }
}

/** Segi-8 chamfer pada jarak [inset] dari tepi (titik sudut = rumus segi-8 dalam bevel; [k] = c + inset*(√2-1)). */
private fun depthOctagon(w: Float, h: Float, inset: Float, k: Float): Path = Path().apply {
    moveTo(k, inset)
    lineTo(w - k, inset)
    lineTo(w - inset, k)
    lineTo(w - inset, h - k)
    lineTo(w - k, h - inset)
    lineTo(k, h - inset)
    lineTo(inset, h - k)
    lineTo(inset, k)
    close()
}

/** Batch 349: garis gradasi 1 titik awal -> 1 titik akhir (kilau tepi kartu). */
private class OrnamentStreak(val brush: Brush, val start: Offset, val end: Offset, val width: Float)

/** Batch 350: satu kilau radial ([brush] berpusat di [center], jari-jari [radius] px). */
private class OrnamentGlow(val brush: Brush, val center: Offset, val radius: Float)

/** Batch 350: pembangkit acak deterministik (LCG) — letak ornamen SAMA tiap gambar ulang, tanpa `kotlin.random`. */
private class OrnamentRng(private var seed: Int) {
    fun next(): Float {
        seed = seed * 1103515245 + 12345
        return ((seed ushr 8) and 0xFFFF) / 65536f
    }
}

/** Batch 500: geometri ornamen kartu "senja kosmos" hasil [buildCardOrnament]: planet bercincin mengintip di atas, komet menyapu tepi bawah.
 *  Path dan brush dibuat SEKALI di cache gambar (ulang hanya saat ukuran/densitas pelat berubah); per frame cuma [drawCardOrnament]. */
private class CardOrnament(
    val spec: DepthOrnament,
    val glow: OrnamentGlow,
    val limb: Rect?,
    val limbStart: Float,
    val limbStyle: Stroke,
    val limbGlowStyle: Stroke,
    val streakA: OrnamentStreak?,
    val streakB: OrnamentStreak?,
    val planet: Brush,
    val planetCenter: Offset,
    val planetRadius: Float,
    val ringBack: Path,
    val ringFront: Path,
    val ringStyle: Stroke,
    val tail: Path,
    val tailBrush: Brush,
    val strands: Path,
    val strandStyle: Stroke,
    val head: Offset,
    val headRadius: Float,
    val stars: Path
)

/** Separuh cincin planet (elips miring) sebagai garis patah halus; [from] 0 = separuh depan, PI = separuh belakang. */
private fun Path.addHalfRing(center: Offset, rx: Float, ry: Float, tilt: Float, from: Double, flip: Float) {
    val cosT = kotlin.math.cos(tilt)
    val sinT = kotlin.math.sin(tilt)
    for (i in 0..16) {
        val t = from + Math.PI * i / 16
        val ex = rx * kotlin.math.cos(t).toFloat()
        val ey = ry * kotlin.math.sin(t).toFloat()
        val x = center.x + flip * (ex * cosT - ey * sinT)
        val y = center.y + flip * (ex * sinT + ey * cosT)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
}

/** Batch 349: bintang 4 sudut (kilau) berpusat di ([x], [y]); [arm] = panjang lengan, [waist] = pinggang. */
private fun Path.addSparkle(x: Float, y: Float, arm: Float, waist: Float) {
    moveTo(x, y - arm)
    lineTo(x + waist, y - waist)
    lineTo(x + arm, y)
    lineTo(x + waist, y + waist)
    lineTo(x, y + arm)
    lineTo(x - waist, y + waist)
    lineTo(x - arm, y)
    lineTo(x - waist, y - waist)
    close()
}

/** Batch 500: susun ornamen pelat [w] x [h] px ([d] = px per dp). Cincin konsentris + siku lama dibuang (keluhan "generik").
 *  Atas: planet bercincin (di sela ikon kiri dan centang kanan). Bawah: komet berekor meruncing di bawah teks. Busur + 2 garis kilau mengikuti
 *  pojok besar ([bigCorner] px; [bevel] = lebar bevel px). Pelat tinggi mendapat [midCount] aksen langka di pita tepi (3 motif, acak deterministik).
 *  [mirror] (kartu status, pojok besar kanan-bawah) memutar semua titik 180 derajat. Pelat terlalu kecil (snackbar, baris pendek) = null. */
private fun buildCardOrnament(
    spec: DepthOrnament,
    w: Float,
    h: Float,
    d: Float,
    mirror: Boolean,
    bigCorner: Float,
    bevel: Float
): CardOrnament? {
    if (w < 150f * d || h < 64f * d) return null
    fun px(x: Float): Float = if (mirror) w - x else x
    fun py(y: Float): Float = if (mirror) h - y else y
    val flip = if (mirror) -1f else 1f
    val rng = OrnamentRng(((w / d).toInt() * 31 + (h / d).toInt()) xor 0x2F6B1A)
    repeat(3) { rng.next() }
    val stars = Path()
    val strands = Path()
    val tail = Path()
    val ringBack = Path()
    val ringFront = Path()
    // Planet: posisi dan kemiringan cincin sedikit berbeda per ukuran kartu.
    val pr = (15f + 3f * rng.next()) * d
    val planetCenter = Offset(px(w * (0.64f + 0.04f * rng.next())), py(7f * d))
    val tilt = -0.34f + 0.12f * rng.next()
    ringBack.addHalfRing(planetCenter, pr * 1.75f, pr * 0.48f, tilt, Math.PI, flip)
    ringFront.addHalfRing(planetCenter, pr * 1.75f, pr * 0.48f, tilt, 0.0, flip)
    val planet = Brush.linearGradient(
        colors = listOf(spec.limb.copy(alpha = 0.60f), spec.ring.copy(alpha = 0.22f)),
        start = Offset(planetCenter.x - pr, planetCenter.y - pr),
        end = Offset(planetCenter.x + pr, planetCenter.y + pr)
    )
    val glow = OrnamentGlow(
        Brush.radialGradient(
            colors = listOf(spec.limb.copy(alpha = 0.20f), spec.limb.copy(alpha = 0f)),
            center = planetCenter,
            radius = 64f * d
        ),
        planetCenter,
        64f * d
    )
    // Komet: ekor meruncing dari kiri-bawah ke kepala di kanan-bawah, tetap di bawah baris teks.
    // B501: komet diturunkan ke bantalan bawah (<= 15 dp dari tepi) agar tidak menimpa baris teks terakhir.
    val head = Offset(px(w - 20f * d), py(h - 9f * d))
    val hr = 2.8f * d
    val tipX = w * 0.09f
    val tipY = h - 3f * d
    tail.moveTo(px(tipX), py(tipY))
    tail.cubicTo(px(w * 0.40f), py(h - 1f * d), px(w * 0.66f), py(h - 14f * d), head.x, head.y - flip * hr)
    tail.lineTo(head.x, head.y + flip * hr)
    tail.cubicTo(px(w * 0.68f), py(h - 6f * d), px(w * 0.42f), py(h), px(tipX), py(tipY))
    tail.close()
    strands.moveTo(px(w * 0.30f), py(h - 5f * d))
    strands.quadraticTo(px(w * 0.60f), py(h - 14f * d), px(w - 28f * d), py(h - 15f * d))
    strands.moveTo(px(w * 0.46f), py(h - 2f * d))
    strands.quadraticTo(px(w * 0.66f), py(h - 3f * d), px(w - 30f * d), py(h - 5f * d))
    val tailBrush = Brush.linearGradient(
        colors = listOf(spec.ring.copy(alpha = 0f), spec.ring.copy(alpha = 0.40f), spec.limb.copy(alpha = 0.75f)),
        start = Offset(px(tipX), py(tipY)),
        end = head
    )
    val inset = bevel + 0.8f * d
    val limbRadius = bigCorner - inset
    val limb: Rect? =
        if (limbRadius > 4f * d) {
            Rect(Offset(if (mirror) w - bigCorner else bigCorner, if (mirror) h - bigCorner else bigCorner), limbRadius)
        } else {
            null
        }
    var streakA: OrnamentStreak? = null
    var streakB: OrnamentStreak? = null
    if (limb != null) {
        val hot = spec.limb.copy(alpha = spec.limbAlpha * 0.95f)
        val cold = spec.limb.copy(alpha = 0f)
        val lenX = minOf(0.5f * w, 220f * d)
        val lenY = minOf(0.3f * h, 130f * d)
        val hx0 = px(bigCorner)
        val hx1 = px(bigCorner + lenX)
        val vy0 = py(bigCorner)
        val vy1 = py(bigCorner + lenY)
        streakA = OrnamentStreak(Brush.horizontalGradient(listOf(hot, cold), startX = hx0, endX = hx1), Offset(hx0, py(inset)), Offset(hx1, py(inset)), 1.4f * d)
        streakB = OrnamentStreak(Brush.verticalGradient(listOf(hot, cold), startY = vy0, endY = vy1), Offset(px(inset), vy0), Offset(px(inset), vy1), 1.4f * d)
    }
    // Kilau kecil di sekitar planet dan kepala komet.
    stars.addSparkle(px(w * 0.47f), py(14f * d), 4.5f * d, 1f * d)
    stars.addSparkle(px(w - 9f * d), py(h - 22f * d), 3f * d, 0.8f * d)
    // Tengah pelat tinggi: aksen langka, motif/sisi/ukuran acak (tidak berulang seragam).
    val midCount = (((h / d) - 260f) / 340f).toInt().coerceIn(0, 6)
    var prevMotif = -1
    for (k in 0 until midCount) {
        val y = 170f * d + (h - 330f * d) * ((k + 0.25f + 0.5f * rng.next()) / midCount)
        val left = rng.next() < 0.5f
        var motif = (rng.next() * 3f).toInt().coerceAtMost(2)
        if (motif == prevMotif) motif = (motif + 1) % 3
        prevMotif = motif
        val sc = 0.8f + 0.5f * rng.next()
        val x = if (left) 9f * d else w - 9f * d
        val dir = if (left) 1f else -1f
        when (motif) {
            0 -> {
                val c = Offset(px(x), py(y))
                stars.addOval(Rect(c, 3f * sc * d))
                strands.addOval(Rect(c.x - 8f * sc * d, c.y - 2.5f * sc * d, c.x + 8f * sc * d, c.y + 2.5f * sc * d))
            }
            1 -> {
                for (i in 0 until 3) {
                    stars.addSparkle(px(x + dir * i * 4f * d), py(y + i * 13f * sc * d), (5f - i) * d, 0.9f * d)
                }
            }
            else -> {
                strands.moveTo(px(x), py(y))
                strands.quadraticTo(px(x + dir * 5f * d), py(y - 14f * sc * d), px(x + dir * 14f * sc * d), py(y - 24f * sc * d))
                stars.addOval(Rect(Offset(px(x), py(y)), 1.8f * d))
            }
        }
    }
    // Debu bintang JARANG: 3-22 titik kecil.
    val dustCount = ((w / d) * (h / d) / 9000f).toInt().coerceIn(3, 22)
    for (i in 0 until dustCount) {
        val x = (0.06f + 0.88f * rng.next()) * w
        val y = (0.05f + 0.90f * rng.next()) * h
        stars.addOval(Rect(Offset(px(x), py(y)), (0.5f + 0.4f * rng.next()) * d))
    }
    return CardOrnament(
        spec = spec,
        glow = glow,
        limb = limb,
        limbStart = if (mirror) 0f else 180f,
        limbStyle = Stroke(width = 1.3f * d),
        limbGlowStyle = Stroke(width = 4f * d),
        streakA = streakA,
        streakB = streakB,
        planet = planet,
        planetCenter = planetCenter,
        planetRadius = pr,
        ringBack = ringBack,
        ringFront = ringFront,
        ringStyle = Stroke(width = 1.6f * d, cap = StrokeCap.Round),
        tail = tail,
        tailBrush = tailBrush,
        strands = strands,
        strandStyle = Stroke(width = 0.8f * d, cap = StrokeCap.Round),
        head = head,
        headRadius = hr,
        stars = stars
    )
}

/** Batch 500: gambar ornamen kartu — 12 titik panggilan gambar TETAP berapa pun tinggi pelat (kilau, 2 busur, 2 garis kilau, cincin belakang,
 *  planet, cincin depan, ekor komet, serat, kepala komet, bintang); tanpa loop, tanpa animasi, tanpa layer, tanpa blur. */
private fun DrawScope.drawCardOrnament(o: CardOrnament) {
    val spec = o.spec
    drawCircle(brush = o.glow.brush, radius = o.glow.radius, center = o.glow.center)
    val limb = o.limb
    if (limb != null) {
        drawArc(
            color = spec.limb.copy(alpha = spec.limbAlpha * 0.22f),
            startAngle = o.limbStart,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = limb.topLeft,
            size = limb.size,
            style = o.limbGlowStyle
        )
        drawArc(
            color = spec.limb.copy(alpha = spec.limbAlpha),
            startAngle = o.limbStart,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = limb.topLeft,
            size = limb.size,
            style = o.limbStyle
        )
    }
    val a = o.streakA
    if (a != null) drawLine(brush = a.brush, start = a.start, end = a.end, strokeWidth = a.width)
    val b = o.streakB
    if (b != null) drawLine(brush = b.brush, start = b.start, end = b.end, strokeWidth = b.width)
    drawPath(o.ringBack, spec.ring.copy(alpha = spec.ringAlpha), style = o.ringStyle)
    drawCircle(brush = o.planet, radius = o.planetRadius, center = o.planetCenter)
    drawPath(o.ringFront, spec.ring.copy(alpha = 0.75f), style = o.ringStyle)
    drawPath(o.tail, o.tailBrush)
    drawPath(o.strands, spec.ring.copy(alpha = spec.ringAlpha), style = o.strandStyle)
    drawCircle(spec.star.copy(alpha = spec.starAlpha), radius = o.headRadius, center = o.head)
    drawPath(o.stars, spec.star.copy(alpha = spec.starAlpha * 0.7f))
}

/** Batch 393 (Aurora Borealis Fase 3): geometri ornamen HUD kartu hasil [buildHudOrnament]. Brush dan path dibuat SEKALI di cache gambar. */
private class HudOrnament(
    val strip: Brush,
    val stripOffset: Offset,
    val stripSize: Size,
    val brackets: Path,
    val bracketColor: Color,
    val bracketStyle: Stroke,
    val cross: Path,
    val crossColor: Color,
    val crossStyle: Stroke
)

/** Batch 397 (video HP 19 Des 2026: titik sudut siku hanya ±2 dp dari busur sudut membulat 12 dp, tampak mepet/bergeser): jarak siku dari tepi pelat
 *  ([radiusPx] = radius sudut itu, [d] = px per dp). Titik sudut siku (e, e) berjarak r(1 - akar2) + akar2 x e dari busur; dipilih >= 4,5 dp (goresan 1 dp +
 *  bibir 2 dp + napas 1,5 dp) -> e = (4,5 dp + r x 0,414) / 1,414 = ±6,7 dp untuk r 12 dp; sudut siku/tanpa radius tetap minimal 5 dp (nilai spesifikasi). */
internal fun hudBracketInset(radiusPx: Float, d: Float): Float =
    max(5f * d, (4.5f * d + radiusPx * (DepthSqrt2 - 1f)) / DepthSqrt2)

/** Batch 393: susun ornamen HUD pelat [w] x [h] px ([d] = px per dp): strip atas 3 dp gradien 3 warna (diinset 10 dp supaya pojok membulat bersih),
 *  siku sudut 10 dp (goresan 2 dp, jarak 5 dp dari tepi) di kiri-atas + kanan-bawah, tanda silang mikro di kanan-atas (header). Pelat kecil
 *  (snackbar, baris pendek) = null, sama dgn ornamen orbit. */
private fun buildHudOrnament(spec: DepthOrnament, w: Float, h: Float, d: Float, radiusTl: Float, radiusBr: Float): HudOrnament? {
    if (w < 150f * d || h < 64f * d) return null
    val edgeTl = hudBracketInset(radiusTl, d)
    val edgeBr = hudBracketInset(radiusBr, d)
    val arm = 10f * d
    val inset = edgeTl
    val strip = Brush.horizontalGradient(
        colors = listOf(
            spec.ring.copy(alpha = spec.ringAlpha),
            spec.limb.copy(alpha = spec.ringAlpha),
            spec.star.copy(alpha = spec.ringAlpha)
        ),
        startX = inset,
        endX = w - inset
    )
    val brackets = Path().apply {
        moveTo(edgeTl, edgeTl + arm)
        lineTo(edgeTl, edgeTl)
        lineTo(edgeTl + arm, edgeTl)
        moveTo(w - edgeBr, h - edgeBr - arm)
        lineTo(w - edgeBr, h - edgeBr)
        lineTo(w - edgeBr - arm, h - edgeBr)
    }
    val half = 3.5f * d
    val cx = w - edgeTl - half
    val cy = edgeTl + half
    val cross = Path().apply {
        moveTo(cx - half, cy)
        lineTo(cx + half, cy)
        moveTo(cx, cy - half)
        lineTo(cx, cy + half)
    }
    return HudOrnament(
        strip = strip,
        stripOffset = Offset(inset, 0f),
        stripSize = Size(w - 2f * inset, 3f * d),
        brackets = brackets,
        bracketColor = spec.limb.copy(alpha = spec.limbAlpha),
        bracketStyle = Stroke(width = 2f * d),
        cross = cross,
        crossColor = spec.ring.copy(alpha = spec.ringAlpha * 0.6f),
        crossStyle = Stroke(width = 1f * d)
    )
}

/** Batch 475: ornamen Synthwave (wadah gambar sama dgn HUD): strip senja di tepi atas + tiga irisan memendek di pojok kanan-bawah. */
private fun buildSunsetOrnament(spec: DepthOrnament, w: Float, h: Float, d: Float): HudOrnament? {
    if (w < 150f * d || h < 64f * d) return null
    val slices = Path().apply {
        for (i in 0..2) {
            val y = h - (8f + i * 5f) * d
            moveTo(w - 8f * d, y)
            lineTo(w - (16f + (2 - i) * 9f) * d, y)
        }
    }
    return HudOrnament(
        strip = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, spec.ring.copy(alpha = spec.ringAlpha), spec.limb.copy(alpha = spec.limbAlpha)),
            startX = 0f,
            endX = w
        ),
        stripOffset = Offset.Zero,
        stripSize = Size(w, 2.5f * d),
        brackets = slices,
        bracketColor = spec.ring.copy(alpha = spec.ringAlpha),
        bracketStyle = Stroke(width = 2f * d),
        cross = Path(),
        crossColor = Color.Transparent,
        crossStyle = Stroke(width = d)
    )
}

/** Batch 478: ornamen Subzero (wadah gambar sama dgn HUD): pin datum kuningan kiri-atas + skala vernier di tepi bawah. */
private fun buildVernierOrnament(spec: DepthOrnament, w: Float, h: Float, d: Float): HudOrnament? {
    if (w < 150f * d || h < 64f * d) return null
    val minor = Path()
    val major = Path()
    var x = 12f * d
    var i = 0
    while (x <= w - 12f * d) {
        val tall = i % 5 == 0
        val target = if (tall) major else minor
        target.moveTo(x, h - 1f * d)
        target.lineTo(x, h - (if (tall) 9f else 5f) * d)
        x += 8f * d
        i++
    }
    return HudOrnament(
        strip = SolidColor(spec.ring.copy(alpha = spec.ringAlpha)),
        stripOffset = Offset(5f * d, 5f * d),
        stripSize = Size(5f * d, 5f * d),
        brackets = minor,
        bracketColor = spec.limb.copy(alpha = spec.limbAlpha),
        bracketStyle = Stroke(width = 1f * d),
        cross = major,
        crossColor = spec.star.copy(alpha = spec.starAlpha),
        crossStyle = Stroke(width = 1f * d)
    )
}

/** Batch 393: gambar ornamen HUD — 3 panggilan gambar TETAP (strip, siku, silang); tanpa loop, animasi, layer, atau blur. Dipanggil dari
 *  `depthPlateSurface` tepat sesudah ornamen orbit (tema HUD tidak punya orbit), di belakang konten. */
private fun DrawScope.drawHudOrnament(o: HudOrnament) {
    drawRect(brush = o.strip, topLeft = o.stripOffset, size = o.stripSize)
    drawPath(o.brackets, o.bracketColor, style = o.bracketStyle)
    drawPath(o.cross, o.crossColor, style = o.crossStyle)
}

/** Batch 349: orbit tipis di dalam knob daya — cincin, 4 titik penanda, satu satelit berhalo; hanya dipakai bila `DepthStyle.ornament` ada.
 *  Geometri dibuat sekali di cache gambar, 4 panggilan gambar, tanpa animasi. */
private fun Modifier.depthKnobOrbit(spec: DepthOrnament): Modifier = if (spec.kind != DepthOrnamentKind.ORBIT) this else drawWithCache {
    val d = density
    val c = Offset(size.width / 2f, size.height / 2f)
    val r = size.minDimension / 2f - 6f * d
    val ticks = Path()
    ticks.addOval(Rect(Offset(c.x + r, c.y), 1.2f * d))
    ticks.addOval(Rect(Offset(c.x, c.y + r), 1.2f * d))
    ticks.addOval(Rect(Offset(c.x - r, c.y), 1.2f * d))
    ticks.addOval(Rect(Offset(c.x, c.y - r), 1.2f * d))
    val sat = Offset(c.x + 0.77f * r, c.y - 0.64f * r)
    val ringStyle = Stroke(width = 0.9f * d)
    val ring = spec.ring.copy(alpha = (spec.ringAlpha * 1.4f).coerceAtMost(1f))
    val star = spec.star.copy(alpha = spec.starAlpha)
    onDrawBehind {
        if (r > 4f * d) {
            drawCircle(ring, radius = r, center = c, style = ringStyle)
            drawPath(ticks, star.copy(alpha = spec.starAlpha * 0.7f))
            drawCircle(star.copy(alpha = spec.starAlpha * 0.22f), radius = 5.5f * d, center = sat)
            drawCircle(star, radius = 2.1f * d, center = sat)
        }
    }
}

/** Batch 405: satu lapis gambar motif knob = path + warna + gaya + geseran (garis ukir = lapis terang bergeser di bawah lapis gelap). */
private class SkeuKnobMotifLayer(
    val path: Path,
    val color: Color,
    val style: DrawStyle,
    val dx: Float = 0f,
    val dy: Float = 0f,
    val brush: Brush? = null
)

/** Batch 405 (permintaan user: knob tiap tema "generik & hampa"): motif ukiran DI DALAM knob per tema (`DepthStyle.knobDecor`).
 *  Semua geometri dibangun SEKALI di cache gambar ([buildKnobMotif], kunci: motif, warna profil, bentuk, mode) dan fase gambar hanya mengulang
 *  <= 4 lapis `drawPath` dari array tetap: tanpa alokasi, animasi, layer luring, blur, atau state. [compact] = thumb slider 22 dp (tengah dibiarkan
 *  kosong untuk titik aksen fitur). `knobDecor == null` = knob polos seperti sebelumnya. */
private fun Modifier.depthKnobMotif(depth: DepthStyle, shape: Shape, compact: Boolean): Modifier {
    val decor = depth.knobDecor ?: return this
    return depthDraw("knobMotif", decor, depth.rimLight, depth.rimShade, shape, compact) {
        val layers = buildKnobMotif(decor, depth, shape, compact, size.width, size.height, this, layoutDirection)
        onDrawBehind {
            for (layer in layers) {
                val brush = layer.brush
                if (brush != null) {
                    drawPath(layer.path, brush, style = layer.style)
                } else if (layer.dx == 0f && layer.dy == 0f) {
                    drawPath(layer.path, layer.color, style = layer.style)
                } else {
                    translate(layer.dx, layer.dy) { drawPath(layer.path, layer.color, style = layer.style) }
                }
            }
        }
    }
}

/** Batch 405: garis tepi bentuk knob yang diciutkan [inset] px ke dalam (salinan, bukan path milik outline). */
private fun knobInsetPath(shape: Shape, w: Float, h: Float, inset: Float, direction: LayoutDirection, den: Density): Path {
    val out = Path()
    val iw = w - 2f * inset
    val ih = h - 2f * inset
    if (iw > 0f && ih > 0f) out.addPath(shape.createOutline(Size(iw, ih), direction, den).toDepthPath(), Offset(inset, inset))
    return out
}

/** Batch 405: geometri motif knob per tema (lihat `DepthKnobMotif`). Garis ukir = bayangan `rimShade` + bibir terang `rimLight` bergeser 0,8 dp
 *  (cahaya kiri-atas); aksen = `decor.tint`/`tint2`. Knob < 12 dp = tanpa motif. Dipanggil hanya dari blok cache gambar. */
private fun buildKnobMotif(
    decor: DepthKnobDecor,
    depth: DepthStyle,
    shape: Shape,
    compact: Boolean,
    w: Float,
    h: Float,
    den: Density,
    direction: LayoutDirection
): Array<SkeuKnobMotifLayer> {
    val d = den.density
    val s = min(w, h)
    if (s < 12f * d) return emptyArray()
    val cx = w / 2f
    val cy = h / 2f
    // Batch 406 (user: siluet kurang tajam / menyatu dgn latar gelap): ukiran lebih pekat (0,55 -> 0,85 / 0,20 -> 0,36).
    val shade = depth.rimShade.copy(alpha = 0.85f)
    val light = depth.rimLight.copy(alpha = 0.36f)
    val tint = decor.tint.copy(alpha = decor.tintAlpha)
    val tint2 = decor.tint2.copy(alpha = decor.tintAlpha)
    val lit = 0.8f * d
    val hair = Stroke(width = 1.25f * d)
    val out = ArrayList<SkeuKnobMotifLayer>(6)
    fun groove(path: Path, style: DrawStyle) {
        out.add(SkeuKnobMotifLayer(path, light, style, lit, lit))
        out.add(SkeuKnobMotifLayer(path, shade, style))
    }
    fun dot(x: Float, y: Float, r: Float): Path = Path().apply { addOval(Rect(Offset(x, y), r)) }
    // Batch 406: SILUET knob (dua lapis sebelum motif): (1) lapisan wajah = kilau vertikal tipis supaya wajah knob lebih terang dari latar gelap;
    // (2) garis tepi (keyline) 1,4 dp mengikuti bentuk knob, terang di sisi cahaya kiri-atas (rimLight) lalu memudar ke aksen tema di kanan-bawah.
    val face = shape.createOutline(Size(w, h), direction, den).toDepthPath()
    val wash = Brush.verticalGradient(
        0f to depth.rimLight.copy(alpha = if (compact) 0.20f else 0.17f),
        1f to depth.rimLight.copy(alpha = 0.03f),
        startY = 0f,
        endY = h
    )
    out.add(SkeuKnobMotifLayer(face, tint, Fill, brush = wash))
    val edgeInset = (if (compact) 0.6f else 0.7f) * d
    val edgeBrush = Brush.linearGradient(
        0f to depth.rimLight.copy(alpha = 0.98f),
        0.55f to depth.rimLight.copy(alpha = 0.55f),
        1f to decor.tint.copy(alpha = 0.90f),
        start = Offset(0f, 0f),
        end = Offset(w, h)
    )
    out.add(SkeuKnobMotifLayer(knobInsetPath(shape, w, h, edgeInset, direction, den), tint, Stroke(width = (if (compact) 1.2f else 1.5f) * d), brush = edgeBrush))
    when (decor.motif) {
        // Batch 473: cakram matahari terbelah (separuh atas utuh, separuh bawah tiga pita).
        DepthKnobMotif.SUNSET -> {
            val r = s / 2f - (if (compact) 4f else 9f) * d
            val disc = Path().apply { addOval(Rect(Offset(cx, cy), r)) }
            val bands = Path().apply {
                addRect(Rect(cx - r, cy - r, cx + r, cy + r * 0.10f))
                addRect(Rect(cx - r, cy + r * 0.24f, cx + r, cy + r * 0.44f))
                addRect(Rect(cx - r, cy + r * 0.60f, cx + r, cy + r * 0.74f))
                addRect(Rect(cx - r, cy + r * 0.88f, cx + r, cy + r))
            }
            val sliced = Path().apply { op(disc, bands, PathOperation.Intersect) }
            out.add(SkeuKnobMotifLayer(sliced, tint, Fill))
        }
        // Batch 478: layar sonar persegi = cincin pahat + garis bidik + titik datum kuningan.
        DepthKnobMotif.SONAR -> {
            val r = s / 2f - (if (compact) 4f else 10f) * d
            groove(dot(cx, cy, r), hair)
            if (!compact) groove(dot(cx, cy, r * 0.52f), hair)
            val reach = r + (if (compact) 1.5f else 5f) * d
            val gap = r * 0.30f
            val cross = Path().apply {
                moveTo(cx - reach, cy)
                lineTo(cx - gap, cy)
                moveTo(cx + gap, cy)
                lineTo(cx + reach, cy)
                moveTo(cx, cy - reach)
                lineTo(cx, cy - gap)
                moveTo(cx, cy + gap)
                lineTo(cx, cy + reach)
            }
            out.add(SkeuKnobMotifLayer(cross, tint, Stroke(width = 1.1f * d)))
            out.add(SkeuKnobMotifLayer(dot(cx + r * 0.62f, cy - r * 0.62f, (if (compact) 1.4f else 2.5f) * d), tint2, Fill))
        }
        DepthKnobMotif.BEAD -> if (compact) {
            val r = s / 2f - 3.5f * d
            groove(dot(cx, cy, r), hair)
            out.add(SkeuKnobMotifLayer(dot(cx - r * 0.55f, cy - r * 0.55f, 1.5f * d), tint, Fill))
        } else {
            val r = s / 2f - 5f * d
            groove(dot(cx, cy, r), hair)
            val crescent = Path().apply { arcTo(Rect(Offset(cx, cy), r - 4f * d), 200f, 55f, true) }
            out.add(SkeuKnobMotifLayer(crescent, tint, Stroke(width = 2.2f * d, cap = StrokeCap.Round)))
        }
        DepthKnobMotif.ARCH -> {
            val inset = (if (compact) 3f else 5f) * d
            groove(knobInsetPath(shape, w, h, inset, direction, den), hair)
            if (!compact) {
                val key = Path().apply {
                    moveTo(cx, inset)
                    lineTo(cx, inset + 6f * d)
                }
                out.add(SkeuKnobMotifLayer(key, tint, Stroke(width = 2.4f * d, cap = StrokeCap.Round)))
            }
        }
        DepthKnobMotif.VEIN -> {
            val m = (if (compact) 5f else 9f) * d
            val ax = m
            val ay = h - m
            val bx = w - m
            val by = m
            val len = sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay))
            val ux = (bx - ax) / len
            val uy = (by - ay) / len
            val vein = Path()
            if (compact) {
                vein.moveTo(ax, ay)
                vein.lineTo(bx, by)
            } else {
                val gap = 17f * d
                val c1x = cx - ux * gap
                val c1y = cy - uy * gap
                val c2x = cx + ux * gap
                val c2y = cy + uy * gap
                vein.moveTo(ax, ay)
                vein.lineTo(c1x, c1y)
                vein.moveTo(c2x, c2y)
                vein.lineTo(bx, by)
                // Urat cabang miring ke arah ujung daun terdekat (seg 0 ke ujung kiri-bawah, seg 1 ke ujung kanan-atas).
                for (seg in 0..1) {
                    val sx = if (seg == 0) ax else c2x
                    val sy = if (seg == 0) ay else c2y
                    val ex = if (seg == 0) c1x else bx
                    val ey = if (seg == 0) c1y else by
                    val fwd = if (seg == 0) -1f else 1f
                    for (t in floatArrayOf(0.4f, 0.75f)) {
                        val px = sx + (ex - sx) * t
                        val py = sy + (ey - sy) * t
                        for (side in floatArrayOf(-1f, 1f)) {
                            vein.moveTo(px, py)
                            vein.lineTo(px + ux * fwd * 6f * d - uy * side * 5f * d, py + uy * fwd * 6f * d + ux * side * 5f * d)
                        }
                    }
                }
            }
            groove(vein, Stroke(width = 1.4f * d, cap = StrokeCap.Round))
            if (!compact) {
                val buds = Path().apply {
                    addOval(Rect(Offset(ax, ay), 1.7f * d))
                    addOval(Rect(Offset(bx, by), 1.7f * d))
                }
                out.add(SkeuKnobMotifLayer(buds, tint, Fill))
            }
        }
        DepthKnobMotif.GRIP -> {
            val k = if (compact) 1f else s / (64f * d)
            val xs = if (compact) floatArrayOf(-7f, 7f) else floatArrayOf(-23.5f, -19f, 19f, 23.5f)
            val rh = (if (compact) 4f else 9.5f * k) * d
            val ridges = Path()
            for (x in xs) {
                ridges.moveTo(cx + x * k * d, cy - rh)
                ridges.lineTo(cx + x * k * d, cy + rh)
            }
            groove(ridges, Stroke(width = 1.8f * d, cap = StrokeCap.Round))
            if (!compact) {
                val edge = Path().apply {
                    moveTo(4f * d, cy - 9f * d * k)
                    lineTo(4f * d, cy + 9f * d * k)
                }
                out.add(SkeuKnobMotifLayer(edge, tint, Stroke(width = 1.6f * d, cap = StrokeCap.Round)))
            }
        }
        DepthKnobMotif.BEZEL -> {
            val inset = (if (compact) 3f else 5f) * d
            groove(knobInsetPath(shape, w, h, inset, direction, den), hair)
            if (!compact) {
                val studs = Path().apply {
                    addOval(Rect(Offset(cx, inset), 1.7f * d))
                    addOval(Rect(Offset(w - inset, cy), 1.7f * d))
                    addOval(Rect(Offset(cx, h - inset), 1.7f * d))
                    addOval(Rect(Offset(inset, cy), 1.7f * d))
                }
                out.add(SkeuKnobMotifLayer(studs, tint, Fill))
            }
        }
        DepthKnobMotif.PLAQUE -> if (compact) {
            val studs = Path().apply {
                addOval(Rect(Offset(cx - 7f * d, cy), 1.2f * d))
                addOval(Rect(Offset(cx + 7f * d, cy), 1.2f * d))
            }
            out.add(SkeuKnobMotifLayer(studs, tint, Fill))
        } else {
            groove(knobInsetPath(shape, w, h, 4.5f * d, direction, den), hair)
            val studs = Path().apply {
                addOval(Rect(Offset(14f * d, 12.5f * d), 1.6f * d))
                addOval(Rect(Offset(w - 14f * d, 12.5f * d), 1.6f * d))
                moveTo(cx, h - 14f * d)
                lineTo(cx + 3f * d, h - 11f * d)
                lineTo(cx, h - 8f * d)
                lineTo(cx - 3f * d, h - 11f * d)
                close()
            }
            out.add(SkeuKnobMotifLayer(studs, tint, Fill))
        }
        // Tombol daya Cosmic Orange sudah punya orbit ornamen (`depthKnobOrbit`, B349): motif ORBIT hanya untuk thumb.
        DepthKnobMotif.ORBIT -> if (compact) {
            val r = s / 2f - 3f * d
            val ring = dot(cx, cy, r)
            out.add(SkeuKnobMotifLayer(ring, tint, Stroke(width = 0.9f * d)))
            out.add(SkeuKnobMotifLayer(dot(cx + 0.77f * r, cy - 0.64f * r, 1.5f * d), tint2, Fill))
        }
        DepthKnobMotif.RETICLE -> {
            val m = (if (compact) 3f else 6.5f) * d
            val leg = (if (compact) 4f else 10f) * d
            val brackets = Path().apply {
                moveTo(w - m - leg, m)
                lineTo(w - m, m)
                lineTo(w - m, m + leg)
                moveTo(m, h - m - leg)
                lineTo(m, h - m)
                lineTo(m + leg, h - m)
            }
            out.add(SkeuKnobMotifLayer(brackets, tint, Stroke(width = (if (compact) 1f else 1.5f) * d)))
            if (!compact) {
                val t = 8.5f * d
                val tl = 3.5f * d
                val ticks = Path().apply {
                    moveTo(cx, t)
                    lineTo(cx, t + tl)
                    moveTo(w - t, cy)
                    lineTo(w - t - tl, cy)
                    moveTo(cx, h - t)
                    lineTo(cx, h - t - tl)
                    moveTo(t, cy)
                    lineTo(t + tl, cy)
                }
                out.add(SkeuKnobMotifLayer(ticks, tint2, Stroke(width = 1.3f * d, cap = StrokeCap.Round)))
            }
        }
    }
    return out.toTypedArray()
}

/** Batch 480: pembatas label seksi Subzero = garis + tik penggaris (3 panggilan gambar). */
private fun CacheDrawScope.buildVernierRule(spec: DepthOrnament, midY: Float, d: Float): DrawResult {
    val minor = Path()
    val major = Path()
    var x = 0f
    var i = 0
    while (x <= size.width) {
        val tall = i % 5 == 0
        val target = if (tall) major else minor
        target.moveTo(x, midY)
        target.lineTo(x, midY + (if (tall) 6f else 3f) * d)
        x += 8f * d
        i++
    }
    val hair = Stroke(width = 1f * d)
    return onDrawBehind {
        drawLine(spec.limb, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 1f * d)
        drawPath(minor, spec.limb, style = hair)
        drawPath(major, spec.star.copy(alpha = spec.starAlpha), style = hair)
    }
}

/** Batch 349: garis hias di kanan label seksi (kilau 4 sudut di pangkal + garis jingga memudar); hanya dipakai bila `DepthStyle.ornament` ada.
 *  2 panggilan gambar, tanpa animasi. */
@Composable
private fun SectionFlourish(spec: DepthOrnament, modifier: Modifier = Modifier) {
    Box(
        modifier.drawWithCache {
            val d = density
            val midY = size.height / 2f
            if (spec.kind == DepthOrnamentKind.HUD) {
                // Batch 393: divider berornamen Aurora Borealis — garis `rail` memudar ke transparan di kedua ujung, titik pusat `active-1`.
                val rail = Brush.horizontalGradient(
                    0f to Color.Transparent,
                    0.2f to spec.rail,
                    0.5f to spec.ring,
                    0.8f to spec.rail,
                    1f to Color.Transparent,
                    startX = 0f,
                    endX = size.width
                )
                val dot = spec.ring.copy(alpha = spec.ringAlpha)
                onDrawBehind {
                    drawLine(brush = rail, start = Offset(0f, midY), end = Offset(size.width, midY), strokeWidth = 1f * d)
                    drawCircle(dot, radius = 2f * d, center = Offset(size.width / 2f, midY))
                }
            } else if (spec.kind == DepthOrnamentKind.VERNIER) {
                buildVernierRule(spec, midY, d)
            } else if (spec.kind == DepthOrnamentKind.LANCET) {
                buildLancetRule(spec, midY, d)
            } else if (spec.kind == DepthOrnamentKind.SPRIG) {
                buildSprigRule(spec, midY, d)
            } else if (spec.kind == DepthOrnamentKind.RACK) {
                buildRackRule(spec, midY, d)
            } else if (spec.kind == DepthOrnamentKind.CREST) {
                buildCrestRule(spec, midY, d)
            } else if (spec.kind == DepthOrnamentKind.ZEN) {
                buildZenRule(spec, midY, d)
            } else if (spec.kind == DepthOrnamentKind.DECK) {
                buildDeckRule(spec, midY, d)
            } else if (spec.kind == DepthOrnamentKind.TIDE) {
                buildTideRule(spec, midY, d)
            } else {
                val line = Brush.horizontalGradient(
                    colors = listOf(spec.ring.copy(alpha = 0.9f), spec.ring.copy(alpha = 0f)),
                    startX = 0f,
                    endX = size.width
                )
                val spark = Path()
                spark.addSparkle(5f * d, midY, 5f * d, 1.1f * d)
                val star = spec.star.copy(alpha = spec.starAlpha)
                onDrawBehind {
                    drawLine(brush = line, start = Offset(12f * d, midY), end = Offset(size.width, midY), strokeWidth = 1f * d)
                    drawPath(spark, star)
                }
            }
        }
    )
}

/** Ornamen Aurora Glass: busur prisma (dua lapis, seperti dispersi kaca) + batu kunci belah ketupat di puncak. */
private class LancetOrnament(val arch: Path, val echo: Path, val keystone: Path, val prism: Brush, val gem: Color, val line: Stroke, val hair: Stroke)

/** Busur sejajar pojok besar pelat, berjarak [inset]; [flip] = kartu cermin (lengkung di bawah). */
private fun lancetArch(w: Float, h: Float, radius: Float, inset: Float, flip: Boolean): Path {
    val r = max(radius - inset, 1f)
    fun y(v: Float) = if (flip) h - v else v
    val turn = if (flip) -90f else 90f
    return Path().apply {
        moveTo(inset, y(min(inset + r * 1.6f, h - inset)))
        lineTo(inset, y(inset + r))
        arcTo(Rect(inset, min(y(inset), y(inset + 2f * r)), inset + 2f * r, max(y(inset), y(inset + 2f * r))), 180f, turn, false)
        lineTo(w - inset - r, y(inset))
        arcTo(Rect(w - inset - 2f * r, min(y(inset), y(inset + 2f * r)), w - inset, max(y(inset), y(inset + 2f * r))), if (flip) 90f else 270f, turn, false)
        lineTo(w - inset, y(min(inset + r * 1.6f, h - inset)))
    }
}

private fun buildLancetOrnament(spec: DepthOrnament, w: Float, h: Float, d: Float, radius: Float, flip: Boolean): LancetOrnament? {
    if (w < 150f * d || h < 64f * d) return null
    val cy = if (flip) h - 6f * d else 6f * d
    val keystone = Path().apply {
        moveTo(w / 2f, cy - 4f * d)
        lineTo(w / 2f + 7f * d, cy)
        lineTo(w / 2f, cy + 4f * d)
        lineTo(w / 2f - 7f * d, cy)
        close()
    }
    return LancetOrnament(
        arch = lancetArch(w, h, radius, 6f * d, flip),
        echo = lancetArch(w, h, radius, 10f * d, flip),
        keystone = keystone,
        prism = Brush.horizontalGradient(
            listOf(
                spec.ring.copy(alpha = spec.ringAlpha),
                spec.limb.copy(alpha = spec.limbAlpha),
                spec.star.copy(alpha = spec.starAlpha)
            ),
            startX = 0f,
            endX = w
        ),
        gem = spec.limb.copy(alpha = spec.limbAlpha),
        line = Stroke(width = 1.4f * d),
        hair = Stroke(width = 0.8f * d)
    )
}

private fun DrawScope.drawLancetOrnament(o: LancetOrnament) {
    drawPath(o.arch, o.prism, style = o.line)
    drawPath(o.echo, o.prism, alpha = 0.35f, style = o.hair)
    drawPath(o.keystone, o.gem)
}

/** Garis label seksi Aurora Glass: benang prisma memudar dengan permata kecil di pangkal. */
private fun CacheDrawScope.buildLancetRule(spec: DepthOrnament, midY: Float, d: Float): DrawResult {
    val line = Brush.horizontalGradient(
        listOf(spec.ring, spec.limb, spec.star.copy(alpha = 0f)),
        startX = 0f,
        endX = size.width
    )
    val gem = Path().apply {
        moveTo(5f * d, midY - 4f * d)
        lineTo(9f * d, midY)
        lineTo(5f * d, midY + 4f * d)
        lineTo(1f * d, midY)
        close()
    }
    return onDrawBehind {
        drawLine(brush = line, start = Offset(13f * d, midY), end = Offset(size.width, midY), strokeWidth = 1f * d)
        drawPath(gem, spec.limb)
    }
}

/** Ornamen Neumorphism: tepi daun di dua pojok besar, ranting pinus di pojok bawah, tiga titik embun. */
private class SprigOrnament(val edge: Path, val sprig: Path, val dew: Path, val edgeColor: Color, val sprigColor: Color, val dewColor: Color, val line: Stroke)

/** [flip] = kartu cermin (pojok besar di kanan-atas dan kiri-bawah). [first]/[second] = radius pojok besar atas/bawah. */
private fun buildSprigOrnament(spec: DepthOrnament, w: Float, h: Float, d: Float, first: Float, second: Float, flip: Boolean): SprigOrnament? {
    if (w < 150f * d || h < 64f * d) return null
    val inset = 6f * d
    val k = 1f - 0.5523f
    fun x(v: Float) = if (flip) w - v else v
    val a = max(first - inset, 1f)
    val b = max(second - inset, 1f)
    val edge = Path().apply {
        moveTo(x(inset), min(inset + a * 1.8f, h - inset))
        lineTo(x(inset), inset + a)
        cubicTo(x(inset), inset + a * k, x(inset + a * k), inset, x(inset + a), inset)
        lineTo(x(min(inset + a * 3f, w - inset)), inset)
        moveTo(x(w - inset), max(h - inset - b * 1.8f, inset))
        lineTo(x(w - inset), h - inset - b)
        cubicTo(x(w - inset), h - inset - b * k, x(w - inset - b * k), h - inset, x(w - inset - b), h - inset)
        lineTo(x(max(w - inset - b * 3f, inset)), h - inset)
    }
    val rootX = w - 16f * d
    val rootY = h - 12f * d
    val sprig = Path().apply {
        moveTo(x(rootX), rootY)
        lineTo(x(rootX - 34f * d), rootY - 22f * d)
        for (i in 1..4) {
            val px = rootX - i * 7f * d
            val py = rootY - i * 4.5f * d
            moveTo(x(px), py)
            lineTo(x(px - 2f * d), py - 9f * d)
            moveTo(x(px), py)
            lineTo(x(px - 10f * d), py + 1f * d)
        }
    }
    val dew = Path().apply {
        listOf(0f to 2.4f, 9f to 1.6f, 15f to 1f).forEach { (dx, r) ->
            addOval(Rect(Offset(x(inset + a * 3f + (6f + dx) * d).coerceIn(inset, w - inset), inset), r * d))
        }
    }
    return SprigOrnament(
        edge = edge,
        sprig = sprig,
        dew = dew,
        edgeColor = spec.ring.copy(alpha = spec.ringAlpha),
        sprigColor = spec.limb.copy(alpha = spec.limbAlpha),
        dewColor = spec.star.copy(alpha = spec.starAlpha),
        line = Stroke(width = 1.3f * d, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawSprigOrnament(o: SprigOrnament) {
    drawPath(o.edge, o.edgeColor, style = o.line)
    drawPath(o.sprig, o.sprigColor, style = o.line)
    drawPath(o.dew, o.dewColor)
}

/** Garis label seksi Neumorphism: tangkai memudar dengan daun kecil di pangkal. */
private fun CacheDrawScope.buildSprigRule(spec: DepthOrnament, midY: Float, d: Float): DrawResult {
    val stem = Brush.horizontalGradient(listOf(spec.ring, spec.ring.copy(alpha = 0f)), startX = 0f, endX = size.width)
    val leaf = Path().apply {
        moveTo(1f * d, midY)
        quadraticTo(6f * d, midY - 7f * d, 13f * d, midY)
        quadraticTo(8f * d, midY + 7f * d, 1f * d, midY)
        close()
    }
    return onDrawBehind {
        drawLine(brush = stem, start = Offset(13f * d, midY), end = Offset(size.width, midY), strokeWidth = 1f * d)
        drawPath(leaf, spec.ring)
    }
}

/** Ornamen Studio Equalizer: dua baut rak di sisi rata kartu "peluru" (sisi bulat 32dp akan memotong baut) dan tangga LED meter di tepi atas. */
private class RackOrnament(val heads: Path, val slots: Path, val low: Path, val high: Path, val metal: Color, val lowColor: Color, val highColor: Color, val line: Stroke)

private fun buildRackOrnament(spec: DepthOrnament, w: Float, h: Float, d: Float, flip: Boolean): RackOrnament? {
    if (w < 150f * d || h < 64f * d) return null
    val inset = 10f * d
    val head = 3.5f * d
    val cut = 2.2f * d
    val heads = Path()
    val slots = Path()
    val side = if (flip) w - inset else inset
    listOf(Offset(side, inset), Offset(side, h - inset)).forEach { c ->
        heads.addOval(Rect(c, head))
        slots.moveTo(c.x - cut, c.y + cut)
        slots.lineTo(c.x + cut, c.y - cut)
    }
    val low = Path()
    val high = Path()
    val start = w - inset - 12f * d - 10f * 6f * d
    for (i in 0 until 10) {
        val left = start + i * 6f * d
        (if (i < 7) low else high).addRect(Rect(left, 5f * d, left + 4f * d, 8f * d))
    }
    return RackOrnament(
        heads = heads,
        slots = slots,
        low = low,
        high = high,
        metal = spec.ring.copy(alpha = spec.ringAlpha),
        lowColor = spec.limb.copy(alpha = spec.limbAlpha),
        highColor = spec.star.copy(alpha = spec.starAlpha),
        line = Stroke(width = 1f * d)
    )
}

private fun DrawScope.drawRackOrnament(o: RackOrnament) {
    drawPath(o.heads, o.metal, style = o.line)
    drawPath(o.slots, o.metal, style = o.line)
    drawPath(o.low, o.lowColor)
    drawPath(o.high, o.highColor)
}

/** Garis label seksi Studio Equalizer: lima batang level kecil lalu rel fader. */
private fun CacheDrawScope.buildRackRule(spec: DepthOrnament, midY: Float, d: Float): DrawResult {
    val bars = Path().apply {
        listOf(5f, 9f, 13f, 8f, 4f).forEachIndexed { i, tall ->
            addRect(Rect(i * 3.5f * d, midY - tall * d / 2f, (i * 3.5f + 2f) * d, midY + tall * d / 2f))
        }
    }
    return onDrawBehind {
        drawPath(bars, spec.limb)
        drawLine(color = spec.ring.copy(alpha = 0.45f), start = Offset(21f * d, midY), end = Offset(size.width, midY), strokeWidth = 1f * d)
    }
}

/** Ornamen Old Money (B503): jahitan kulit mengikuti sudut chamfer, siku kuningan bersegitiga, segel claret berpita garis,
 *  dan medali daun salam samar di kanan bawah. Semua path dibuat sekali di cache gambar. */
private class CrestOrnament(
    val stitch: Path,
    val caps: Path,
    val arms: Path,
    val medal: Path,
    val leaves: Path,
    val seal: Path,
    val rule: Path,
    val gilt: Color,
    val faint: Color,
    val wax: Color,
    val line: Stroke,
    val thread: Stroke
)

private fun buildCrestOrnament(spec: DepthOrnament, w: Float, h: Float, d: Float): CrestOrnament? {
    if (w < 150f * d || h < 64f * d) return null
    val s = 5.5f * d
    val c = 6f * d
    val stitch = Path().apply {
        moveTo(s + c, s)
        lineTo(w - s - c, s)
        lineTo(w - s, s + c)
        lineTo(w - s, h - s - c)
        lineTo(w - s - c, h - s)
        lineTo(s + c, h - s)
        lineTo(s, h - s - c)
        lineTo(s, s + c)
        close()
    }
    val caps = Path()
    val arms = Path()
    listOf(false to false, true to false, false to true, true to true).forEach { (right, bottom) ->
        val x = if (right) w - 9f * d else 9f * d
        val y = if (bottom) h - 9f * d else 9f * d
        val sx = if (right) -d else d
        val sy = if (bottom) -d else d
        caps.moveTo(x, y)
        caps.lineTo(x + 8f * sx, y)
        caps.lineTo(x, y + 8f * sy)
        caps.close()
        arms.moveTo(x + 20f * sx, y)
        arms.lineTo(x + 11f * sx, y)
        arms.moveTo(x, y + 20f * sy)
        arms.lineTo(x, y + 11f * sy)
    }
    val cx = w - 34f * d
    val cy = h - 32f * d
    val medal = Path().apply {
        addOval(Rect(Offset(cx, cy), 19f * d))
        addOval(Rect(Offset(cx, cy), 6f * d))
    }
    val leaves = Path().apply {
        for (i in 0 until 14) {
            val a = (i + 0.5f) * (Math.PI.toFloat() * 2f / 14f)
            val x = cx + kotlin.math.cos(a) * 13f * d
            val y = cy + kotlin.math.sin(a) * 13f * d
            addOval(Rect(Offset(x, y), 2.2f * d))
        }
    }
    val mid = w / 2f
    val seal = Path().apply {
        moveTo(mid, 3.5f * d)
        lineTo(mid + 6f * d, 9.5f * d)
        lineTo(mid, 15.5f * d)
        lineTo(mid - 6f * d, 9.5f * d)
        close()
    }
    val rule = Path().apply {
        listOf(-1f, 1f).forEach { side ->
            moveTo(mid + side * 10f * d, 8f * d)
            lineTo(mid + side * 34f * d, 8f * d)
            moveTo(mid + side * 10f * d, 11f * d)
            lineTo(mid + side * 24f * d, 11f * d)
        }
    }
    return CrestOrnament(
        stitch = stitch,
        caps = caps,
        arms = arms,
        medal = medal,
        leaves = leaves,
        seal = seal,
        rule = rule,
        gilt = spec.ring.copy(alpha = spec.ringAlpha),
        faint = spec.limb.copy(alpha = spec.limbAlpha),
        wax = spec.star.copy(alpha = spec.starAlpha),
        line = Stroke(width = 1.1f * d),
        thread = Stroke(width = 0.9f * d, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * d, 3f * d)))
    )
}

private fun DrawScope.drawCrestOrnament(o: CrestOrnament) {
    drawPath(o.stitch, o.faint, style = o.thread)
    drawPath(o.medal, o.gilt, alpha = 0.18f, style = o.line)
    drawPath(o.leaves, o.gilt, alpha = 0.18f)
    drawPath(o.caps, o.gilt)
    drawPath(o.arms, o.gilt, style = o.line)
    drawPath(o.rule, o.faint, style = o.line)
    drawPath(o.seal, o.wax)
    drawPath(o.seal, o.gilt, style = o.line)
}

/** Garis label seksi Old Money: garis emas ganda dengan segel kecil di pangkal. */
private fun CacheDrawScope.buildCrestRule(spec: DepthOrnament, midY: Float, d: Float): DrawResult {
    val seal = Path().apply {
        moveTo(5f * d, midY - 5f * d)
        lineTo(10f * d, midY)
        lineTo(5f * d, midY + 5f * d)
        lineTo(0f, midY)
        close()
    }
    return onDrawBehind {
        drawPath(seal, spec.star)
        listOf(-1.5f, 1.5f).forEach { off ->
            drawLine(color = spec.ring.copy(alpha = 0.55f), start = Offset(14f * d, midY + off * d), end = Offset(size.width, midY + off * d), strokeWidth = 0.8f * d)
        }
    }
}

/** Ornamen Serene M3: sapuan kuas di tepi atas, daun bambu menjuntai di kanan atas, riak air, dan tumpukan batu di kanan bawah. */
private class ZenOrnament(val brush: Path, val leaves: Path, val twig: Path, val ripples: Path, val cairn: Path, val sage: Color, val lilac: Color, val pebble: Color, val line: Stroke)

/** Sapuan kuas: tebal di pangkal, meruncing di ujung. */
private fun zenBrushStroke(from: Float, to: Float, y: Float, d: Float) = Path().apply {
    moveTo(from, y)
    quadraticTo((from + to) / 2f, y - 3f * d, to, y)
    quadraticTo((from + to) / 2f, y + 1f * d, from + 2f * d, y + 3f * d)
    close()
}

private fun Path.addZenLeaf(x: Float, y: Float, dx: Float, dy: Float) {
    moveTo(x, y)
    quadraticTo(x + dx / 2f - dy * 0.25f, y + dy / 2f + dx * 0.25f, x + dx, y + dy)
    quadraticTo(x + dx / 2f + dy * 0.25f, y + dy / 2f - dx * 0.25f, x, y)
    close()
}

private fun buildZenOrnament(spec: DepthOrnament, w: Float, h: Float, d: Float): ZenOrnament? {
    if (w < 150f * d || h < 64f * d) return null
    val twig = Path().apply {
        moveTo(w - 14f * d, 6f * d)
        quadraticTo(w - 34f * d, 8f * d, w - 52f * d, 5f * d)
    }
    val leaves = Path().apply {
        addZenLeaf(w - 24f * d, 7f * d, -10f * d, 13f * d)
        addZenLeaf(w - 34f * d, 7f * d, -3f * d, 15f * d)
        addZenLeaf(w - 44f * d, 6f * d, -14f * d, 8f * d)
    }
    val ripples = Path().apply {
        listOf(26f, 36f, 46f).forEach { addArc(Rect(Offset(w, 0f), it * d), 90f, 90f) }
    }
    val cairn = Path().apply {
        addOval(Rect(w - 34f * d, h - 11f * d, w - 16f * d, h - 5f * d))
        addOval(Rect(w - 31f * d, h - 15f * d, w - 19f * d, h - 11f * d))
        addOval(Rect(w - 28f * d, h - 18f * d, w - 22f * d, h - 15f * d))
    }
    return ZenOrnament(
        brush = zenBrushStroke(16f * d, w * 0.46f, 4f * d, d),
        leaves = leaves,
        twig = twig,
        ripples = ripples,
        cairn = cairn,
        sage = spec.ring.copy(alpha = spec.ringAlpha),
        lilac = spec.limb.copy(alpha = spec.limbAlpha),
        pebble = spec.star.copy(alpha = spec.starAlpha),
        line = Stroke(width = 1f * d)
    )
}

private fun DrawScope.drawZenOrnament(o: ZenOrnament) {
    drawPath(o.ripples, o.lilac, alpha = 0.6f, style = o.line)
    drawPath(o.brush, o.sage)
    drawPath(o.twig, o.sage, style = o.line)
    drawPath(o.leaves, o.pebble)
    drawPath(o.cairn, o.sage)
}

/** Garis label seksi Serene M3: ensō mungil lalu sapuan kuas. */
private fun CacheDrawScope.buildZenRule(spec: DepthOrnament, midY: Float, d: Float): DrawResult {
    val stroke = zenBrushStroke(16f * d, size.width, midY, d)
    val ring = Stroke(width = 1.8f * d, cap = StrokeCap.Round)
    return onDrawBehind {
        drawArc(spec.star, -50f, 310f, false, topLeft = Offset(1f * d, midY - 5f * d), size = Size(10f * d, 10f * d), style = ring)
        drawPath(stroke, spec.ring.copy(alpha = 0.55f))
    }
}

/** Ornamen Tape Deck: garis balap tiga warna, alur terukir di sekeliling pelat, empat sekrup, dan lampu pilot berhalo. */
private class DeckOrnament(val groove: Path, val screws: Path, val stripes: List<Pair<Path, Color>>, val lamp: Offset, val lampColor: Color, val lampRadius: Float, val line: Stroke)

private fun buildDeckOrnament(spec: DepthOrnament, w: Float, h: Float, d: Float): DeckOrnament? {
    if (w < 150f * d || h < 64f * d) return null
    val groove = Path().apply { addRect(Rect(5f * d, 12f * d, w - 5f * d, h - 5f * d)) }
    val screws = Path()
    listOf(Offset(10f * d, h - 10f * d), Offset(w - 10f * d, h - 10f * d)).forEach { c ->
        screws.addOval(Rect(c, 3.2f * d))
        screws.moveTo(c.x - 2f * d, c.y)
        screws.lineTo(c.x + 2f * d, c.y)
    }
    val stripes = listOf(
        spec.ring.copy(alpha = spec.ringAlpha),
        spec.limb.copy(alpha = spec.limbAlpha),
        spec.star.copy(alpha = spec.starAlpha)
    ).mapIndexed { i, color ->
        val top = (2f + i * 3f) * d
        Path().apply { addRect(Rect(8f * d, top, w * 0.42f - i * 9f * d, top + 2f * d)) } to color
    }
    return DeckOrnament(
        groove = groove,
        screws = screws,
        stripes = stripes,
        lamp = Offset(w - 14f * d, 7f * d),
        lampColor = spec.ring,
        lampRadius = 2.6f * d,
        line = Stroke(width = 1f * d)
    )
}

private fun DrawScope.drawDeckOrnament(o: DeckOrnament) {
    drawPath(o.groove, Color.Black.copy(alpha = 0.45f), style = o.line)
    drawPath(o.screws, Color(0xFF90948E), style = o.line)
    o.stripes.forEach { drawPath(it.first, it.second) }
    drawCircle(o.lampColor.copy(alpha = 0.22f), radius = o.lampRadius * 2.2f, center = o.lamp)
    drawCircle(o.lampColor, radius = o.lampRadius, center = o.lamp)
}

/** Garis label seksi Tape Deck: kaset mungil (dua reel) lalu pita. */
private fun CacheDrawScope.buildDeckRule(spec: DepthOrnament, midY: Float, d: Float): DrawResult {
    val hub = Stroke(width = 1.4f * d)
    return onDrawBehind {
        drawCircle(color = spec.ring, radius = 4f * d, center = Offset(5f * d, midY), style = hub)
        drawCircle(color = spec.ring, radius = 4f * d, center = Offset(17f * d, midY), style = hub)
        listOf(spec.ring, spec.limb, spec.star).forEachIndexed { i, color ->
            val y = midY + (i - 1) * 2.5f * d
            drawLine(color = color.copy(alpha = 0.6f), start = Offset(25f * d, y), end = Offset(size.width, y), strokeWidth = 1f * d)
        }
    }
}

/** Ornamen Obsidian Tide: kilap pecahan kaca di pojok kanan atas, serpih obsidian, dan dua garis pasang di tepi bawah. */
private class TideOrnament(val glint: Path, val shard: Path, val facet: Path, val crest: Path, val swell: Path, val tide: Brush, val foam: Color, val pearl: Color, val line: Stroke, val bold: Stroke)

private fun tideLine(from: Float, to: Float, y: Float, amp: Float, length: Float) = Path().apply {
    moveTo(from, y)
    var x = from
    var up = true
    while (x < to) {
        val next = min(x + length / 2f, to)
        quadraticTo((x + next) / 2f, if (up) y - amp else y + amp, next, y)
        x = next
        up = !up
    }
}

private fun buildTideOrnament(spec: DepthOrnament, w: Float, h: Float, d: Float, radius: Float): TideOrnament? {
    if (w < 150f * d || h < 64f * d) return null
    val inset = 5f * d
    val r = max(min(radius, h / 2f) - inset, 1f)
    val glint = Path().apply {
        moveTo(w - inset - r - 34f * d, inset)
        lineTo(w - inset - r, inset)
        arcTo(Rect(w - inset - 2f * r, inset, w - inset, inset + 2f * r), 270f, 90f, false)
    }
    val left = w - inset - r - 58f * d
    val shard = Path().apply {
        moveTo(left, 1f * d)
        lineTo(left + 18f * d, 1f * d)
        lineTo(left + 7f * d, 11f * d)
        close()
    }
    val facet = Path().apply {
        moveTo(left + 7f * d, 11f * d)
        lineTo(left + 9f * d, 1f * d)
    }
    return TideOrnament(
        glint = glint,
        shard = shard,
        facet = facet,
        crest = tideLine(r, w - r, h - 8f * d, 2.5f * d, 34f * d),
        swell = tideLine(r + 14f * d, w - r - 14f * d, h - 5f * d, 2f * d, 46f * d),
        tide = Brush.horizontalGradient(
            listOf(spec.limb.copy(alpha = 0f), spec.ring.copy(alpha = spec.ringAlpha), spec.limb.copy(alpha = 0f)),
            startX = 0f,
            endX = w
        ),
        foam = spec.ring.copy(alpha = spec.ringAlpha),
        pearl = spec.star.copy(alpha = spec.starAlpha),
        line = Stroke(width = 1f * d),
        bold = Stroke(width = 1.6f * d, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawTideOrnament(o: TideOrnament) {
    drawPath(o.glint, o.pearl, style = o.bold)
    drawPath(o.shard, o.foam, alpha = 0.35f)
    drawPath(o.shard, o.foam, style = o.line)
    drawPath(o.facet, o.pearl, style = o.line)
    drawPath(o.crest, o.tide, style = o.line)
    drawPath(o.swell, o.tide, alpha = 0.55f, style = o.line)
}

/** Garis label seksi Obsidian Tide: bulan sabit lalu ombak yang memudar. */
private fun CacheDrawScope.buildTideRule(spec: DepthOrnament, midY: Float, d: Float): DrawResult {
    val fade = Brush.horizontalGradient(listOf(spec.ring, spec.limb.copy(alpha = 0f)), startX = 0f, endX = size.width)
    return onDrawBehind {
        drawLine(fade, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 1.2f * d)
    }
}

/** Sapuan kuas aurora (Aurora Borealis): badan kuas meruncing bertepi lembut, serat halus, dan cipratan di ujung. Warna ikut fase.
 *  B498: memudar dari kiri dan alpha diturunkan supaya teks di atasnya tidak tersamar. */
private class AuroraSwash(val body: Path, val bristles: Path, val fine: Path, val splatter: Path, val accent: Path, val paint: Brush, val soft: Stroke, val line: Stroke, val hair: Stroke)

private fun buildAuroraSwash(spec: DepthOrnament, w: Float, h: Float, d: Float): AuroraSwash? {
    if (w < 150f * d || h < 44f * d) return null
    val from = w * 0.38f
    val span = w - from
    val body = Path().apply {
        moveTo(from, h * 0.92f)
        cubicTo(from + span * 0.30f, h * 0.45f, from + span * 0.62f, h * 0.95f, w, h * 0.16f)
        lineTo(w, h * 0.52f)
        cubicTo(from + span * 0.66f, h * 1.14f, from + span * 0.32f, h * 0.70f, from, h * 0.92f)
        close()
    }
    val bristles = Path()
    val fine = Path()
    for (i in 0 until 9) {
        val lift = (i - 4) * 0.055f * h
        val start = from - span * 0.08f + (i % 4) * span * 0.07f
        val end = w - (i % 3) * span * 0.09f
        (if (i % 2 == 0) bristles else fine).apply {
            moveTo(start, h * 0.90f + lift * 0.4f)
            cubicTo(from + span * 0.31f, h * 0.56f + lift, from + span * 0.64f, h * 1.02f + lift, end, h * 0.30f + lift)
        }
    }
    val splatter = Path().apply {
        listOf(Triple(0.00f, 0.74f, 1.8f), Triple(-0.06f, 0.83f, 1.1f), Triple(0.05f, 0.62f, 0.9f), Triple(0.93f, 0.08f, 1.4f)).forEach { (x, y, r) ->
            addOval(Rect(Offset(from + span * x, h * y), r * d))
        }
    }
    // Sentuhan kedua: goresan pendek di tepi atas kiri.
    val accent = Path().apply {
        moveTo(w * 0.07f, 7f * d)
        quadraticTo(w * 0.20f, 2f * d, w * 0.36f, 5f * d)
        quadraticTo(w * 0.21f, 6f * d, w * 0.08f, 10f * d)
        close()
    }
    return AuroraSwash(
        body = body,
        bristles = bristles,
        fine = fine,
        splatter = splatter,
        accent = accent,
        paint = Brush.horizontalGradient(
            0f to spec.ring.copy(alpha = 0.70f),
            0.36f to spec.ring.copy(alpha = 0.20f),
            0.70f to spec.limb.copy(alpha = 0.75f),
            1f to spec.star,
            startX = 0f,
            endX = w
        ),
        soft = Stroke(width = 6f * d, cap = StrokeCap.Round, join = StrokeJoin.Round),
        line = Stroke(width = 1.4f * d, cap = StrokeCap.Round),
        hair = Stroke(width = 0.7f * d, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawAuroraSwash(o: AuroraSwash) {
    drawPath(o.body, o.paint, alpha = 0.05f, style = o.soft)
    drawPath(o.body, o.paint, alpha = 0.10f)
    drawPath(o.bristles, o.paint, alpha = 0.14f, style = o.line)
    drawPath(o.fine, o.paint, alpha = 0.18f, style = o.hair)
    drawPath(o.splatter, o.paint, alpha = 0.25f)
    drawPath(o.accent, o.paint, alpha = 0.35f)
}

/** Dekorasi pelat timbul: permukaan ter-bake + grain + alur ukir + bevel FACET 8 sisi (bentuk
 *  chamfer [chamfer] seragam), bagian yang aktif menurut [parts]. Tiap facet (atas, kanan, bawah,
 *  kiri, 4 diagonal) diwarnai menurut `dot(normal, arahCahaya)`: > 0 = sorot gading (alpha skala
 *  cos), < 0 = hitam hangat — seperti pelat logam/kulit di-emboss dgn sumber cahaya tunggal.
 *  [tint] (kartu bertint) menggeser permukaan & sorot ke warna status. [bevel] = lebar facet.
 *  B187: bila `style.corner == ROUND`, [chamfer] dibaca sebagai RADIUS sudut & facet/alur ukir
 *  mengikuti busur (`depthRoundFacets`/`depthRoundFrame`); `CHAMFER` = segi-8 persis seperti B186.
 *  B217: [corners] non-null (hanya berlaku di gaya ROUND) = radius per-pojok (`depthCornerFacets`/
 *  `depthCornerFrame`, diskalakan muat seperti Compose); null = jalur seragam B187 TANPA perubahan.
 *  B348: bila [parts] memuat ornamen dan `style.ornament` ada, ornamen kartu digambar sesudah butiran, sebelum alur ukir + bevel. */
private fun Modifier.depthPlateSurface(
    style: DepthStyle,
    chamfer: Dp,
    parts: DepthParts = DepthPartsPlate,
    tint: Color? = null,
    bevel: Dp = style.bevelWidth,
    corners: DepthCorners? = null
): Modifier = depthDraw("plateSurface", style, chamfer, parts, tint, bevel, corners) {
    val w = size.width
    val h = size.height
    val lit = if (tint != null) lerp(style.rimLight, tint, 0.28f) else style.rimLight
    val b = bevel.toPx()
    val c = min(chamfer.toPx(), min(w, h) / 2f)
    val k = c + b * (DepthSqrt2 - 1f)
    val round = style.corner == DepthCorner.ROUND
    val cornerPx: FloatArray? = if (corners != null && round) depthFitCorners(corners, w, h) else null
    val frameInset = style.frameInset.toPx()
    val frameShiftX = 0.8.dp.toPx()
    val frameShiftY = 0.9.dp.toPx()
    val frameStroke = 1.dp.toPx()
    val framePath: Path? =
        if (parts.frame && frameInset > 0f && w > frameInset * 4f && h > frameInset * 4f) {
            if (round && cornerPx != null) {
                depthCornerFrame(w, h, frameInset, cornerPx)
            } else if (round) {
                depthRoundFrame(w, h, frameInset, c)
            } else {
                depthOctagon(w, h, frameInset, c + frameInset * (DepthSqrt2 - 1f))
            }
        } else {
            null
        }
    val face: ImageBitmap? =
        if (parts.face && w >= 4f && h >= 4f) {
            DepthBitmapStore.get(DepthStoreKey(4, 0, 0, 1f, null, style, tint)) { renderDepthFace(style, tint) }
        } else {
            null
        }
    val bevelOn = parts.bevel && w >= 4f && h >= 4f
    val facets = ArrayList<Pair<Path, Color>>(if (round) 4 + 4 * DepthCornerSteps else 8)
    if (bevelOn && round && cornerPx != null) {
        depthCornerFacets(facets, w, h, cornerPx, b, lit, style)
    } else if (bevelOn && round) {
        depthRoundFacets(facets, w, h, c, b, lit, style)
    } else if (bevelOn) {
        // Segi-8 luar (O) & dalam (I, inset b). Facet i = O[i] -> O[i+1] -> I[i+1] -> I[i].
        val ox = floatArrayOf(c, w - c, w, w, w - c, c, 0f, 0f)
        val oy = floatArrayOf(0f, 0f, c, h - c, h, h, h - c, c)
        val ix = floatArrayOf(k, w - k, w - b, w - b, w - k, k, b, b)
        val iy = floatArrayOf(b, b, k, h - k, h - b, h - b, h - k, k)
        // Normal keluar tiap facet, urut: atas, kanan-atas, kanan, kanan-bawah, bawah, kiri-bawah, kiri, kiri-atas.
        val nx = floatArrayOf(0f, 0.7071f, 1f, 0.7071f, 0f, -0.7071f, -1f, -0.7071f)
        val ny = floatArrayOf(-1f, -0.7071f, 0f, 0.7071f, 1f, 0.7071f, 0f, -0.7071f)
        for (i in 0 until 8) {
            val j = (i + 1) % 8
            val l = nx[i] * style.lightX + ny[i] * style.lightY
            val scaled = min(1f, abs(l) / 0.83f)
            val color = if (l > 0f) {
                lit.copy(alpha = style.rimLightAlpha * scaled)
            } else {
                style.rimShade.copy(alpha = style.rimShadeAlpha * scaled)
            }
            val quad = Path().apply {
                moveTo(ox[i], oy[i])
                lineTo(ox[j], oy[j])
                lineTo(ix[j], iy[j])
                lineTo(ix[i], iy[i])
                close()
            }
            facets.add(Pair(quad, color))
        }
    }
    val ornamentSpec = style.ornament
    val ornament: CardOrnament? =
        if (parts.ornament && ornamentSpec != null && ornamentSpec.kind == DepthOrnamentKind.ORBIT) {
            val mirror = corners != null && corners == style.tintedCardCorners
            buildCardOrnament(ornamentSpec, w, h, density, mirror, cornerPx?.get(if (mirror) 2 else 0) ?: 0f, b)
        } else {
            null
        }
    // Batch 393 (Aurora Borealis Fase 3): ornamen HUD = jenis lain dari ornamen orbit; dibangun di cache gambar, dipanggang bersama pelat.
    val hud: HudOrnament? =
        if (parts.ornament && ornamentSpec != null && ornamentSpec.kind == DepthOrnamentKind.HUD) {
            buildHudOrnament(ornamentSpec, w, h, density, cornerPx?.get(0) ?: c, cornerPx?.get(2) ?: c)
        } else if (parts.ornament && ornamentSpec != null && ornamentSpec.kind == DepthOrnamentKind.SUNSET) {
            buildSunsetOrnament(ornamentSpec, w, h, density)
        } else if (parts.ornament && ornamentSpec != null && ornamentSpec.kind == DepthOrnamentKind.VERNIER) {
            buildVernierOrnament(ornamentSpec, w, h, density)
        } else {
            null
        }
    val lancet: LancetOrnament? =
        if (parts.ornament && ornamentSpec != null && ornamentSpec.kind == DepthOrnamentKind.LANCET) {
            val flip = corners != null && corners == style.tintedCardCorners
            buildLancetOrnament(ornamentSpec, w, h, density, cornerPx?.get(if (flip) 2 else 0) ?: c, flip)
        } else {
            null
        }
    val sprig: SprigOrnament? =
        if (parts.ornament && ornamentSpec != null && ornamentSpec.kind == DepthOrnamentKind.SPRIG) {
            val flip = corners != null && corners == style.tintedCardCorners
            buildSprigOrnament(ornamentSpec, w, h, density, cornerPx?.get(if (flip) 1 else 0) ?: c, cornerPx?.get(if (flip) 3 else 2) ?: c, flip)
        } else {
            null
        }
    val rack: RackOrnament? =
        if (parts.ornament && ornamentSpec != null && ornamentSpec.kind == DepthOrnamentKind.RACK) {
            buildRackOrnament(ornamentSpec, w, h, density, corners != null && corners == style.tintedCardCorners)
        } else {
            null
        }
    val crest: CrestOrnament? =
        if (parts.ornament && ornamentSpec != null && ornamentSpec.kind == DepthOrnamentKind.CREST) {
            buildCrestOrnament(ornamentSpec, w, h, density)
        } else {
            null
        }
    val zen: ZenOrnament? =
        if (parts.ornament && ornamentSpec != null && ornamentSpec.kind == DepthOrnamentKind.ZEN) {
            buildZenOrnament(ornamentSpec, w, h, density)
        } else {
            null
        }
    val deck: DeckOrnament? =
        if (parts.ornament && ornamentSpec != null && ornamentSpec.kind == DepthOrnamentKind.DECK) {
            buildDeckOrnament(ornamentSpec, w, h, density)
        } else {
            null
        }
    val tide: TideOrnament? =
        if (parts.ornament && ornamentSpec != null && ornamentSpec.kind == DepthOrnamentKind.TIDE) {
            buildTideOrnament(ornamentSpec, w, h, density, cornerPx?.get(1) ?: c)
        } else {
            null
        }
    val swash: AuroraSwash? =
        if (parts.ornament && ornamentSpec != null && ornamentSpec.kind == DepthOrnamentKind.HUD) {
            buildAuroraSwash(ornamentSpec, w, h, density)
        } else {
            null
        }
    val wi = w.roundToInt()
    val hi = h.roundToInt()
    val ops: DrawScope.() -> Unit = {
        if (face != null) drawImage(face, dstSize = IntSize(wi, hi))
        if (parts.grain && style.grainAlpha > 0f) drawRect(brush = DepthGrainBrush, alpha = style.grainAlpha)
        if (ornament != null) drawCardOrnament(ornament)
        if (swash != null) drawAuroraSwash(swash)
        if (hud != null) drawHudOrnament(hud)
        if (lancet != null) drawLancetOrnament(lancet)
        if (sprig != null) drawSprigOrnament(sprig)
        if (rack != null) drawRackOrnament(rack)
        if (crest != null) drawCrestOrnament(crest)
        if (zen != null) drawZenOrnament(zen)
        if (deck != null) drawDeckOrnament(deck)
        if (tide != null) drawTideOrnament(tide)
        if (framePath != null) {
            drawPath(framePath, style.rimShade.copy(alpha = 0.40f), style = Stroke(width = frameStroke))
            translate(left = frameShiftX, top = frameShiftY) {
                drawPath(framePath, lit.copy(alpha = 0.09f), style = Stroke(width = frameStroke))
            }
        }
        for (f in facets) drawPath(f.first, f.second)
    }
    // Batch 386 (Fase 6, arahan user: komponen tema dipanggang sekali, nol rekomposisi): butiran + ornamen + alur ukir (+ bagian lain bila aktif)
    // dirender SEKALI ke bitmap seukuran pelat lewat `ops` yang sama (urutan lapis identik), dipakai ulang lintas rekomposisi/tab lewat cache
    // global; per frame hanya 1 `drawImage`. Ukuran nol/terlalu besar = gambar langsung (fallback). Overlay depan (`front`) tak dipanggang.
    // Butiran saja = 1 operasi gambar (kotak ber-shader) -> tak ada yang dihemat dari bitmap; dipanggang hanya bila ada ornamen/alur ukir/facet/permukaan.
    val worthBaking = ornament != null || hud != null || lancet != null || sprig != null || rack != null || crest != null || zen != null || deck != null || tide != null || swash != null || framePath != null || facets.isNotEmpty() || face != null
    val bakedWidth = ceil(w).toInt()
    val bakedHeight = ceil(h).toInt()
    val baked: ImageBitmap? =
        if (!parts.front && worthBaking && w >= 4f && h >= 4f && bakedWidth.toLong() * bakedHeight.toLong() <= DEPTH_DECOR_MAX_PIXELS) {
            val densityScope: Density = this
            val direction = layoutDirection
            DepthBitmapStore.get(
                DepthStoreKey(5, bakedWidth, bakedHeight, density, null, style, listOf(parts, tint, chamfer, bevel, corners))
            ) {
                val bmp = ImageBitmap(bakedWidth, bakedHeight, ImageBitmapConfig.Argb8888)
                CanvasDrawScope().draw(densityScope, direction, GfxCanvas(bmp), Size(bakedWidth.toFloat(), bakedHeight.toFloat()), ops)
                bmp
            }
        } else {
            null
        }
    if (parts.front) {
        onDrawWithContent {
            drawContent()
            ops()
        }
    } else if (baked != null) {
        onDrawBehind { drawImage(baked) }
    } else {
        onDrawBehind(ops)
    }
}

/** Batch 451: butiran mengikuti bentuk elemen kecil (soket, lintasan sakelar, trek & thumb slider): 1 `drawPath` ber-shader, path di-cache;
 *  tanpa bitmap, clip, alur ukir, atau ornamen. `style == null` (tema tanpa kedalaman) = tanpa perubahan. */
private fun Modifier.depthGrainOn(style: DepthStyle?, shape: Shape): Modifier =
    if (style == null) this else depthDraw("grainOn", style, shape) {
        val path = shape.createOutline(size, layoutDirection, this).toDepthPath()
        onDrawBehind { drawPath(path, DepthGrainBrush, alpha = style.grainAlpha) }
    }

/** Bentuk kunci: sudut tema (tombol/tab; chamfer Old Money/Serene, membulat tema lain — lihat
 *  `depthCornerShape`), pil (preset), bundar (tombol ikon). */
private enum class DepthKeyShape { Chamfer, Pill, Circle }

/** Keadaan diam kunci: [Raised] = timbul; [Flat] = tak terlihat sampai aktif/ditekan (tab tak terpilih). */
private enum class DepthRest { Raised, Flat }

/** Kunci fisik serbaguna (tombol, pil, tombol ikon). Batch 370 (Fase 3 relief): digambar mesin relief (`reliefPush`): diam = timbul
 *  (ekstrusi padat 3 dp, tanpa blur); ditekan = bergeser (3,3) dp lalu cekung. [enamel] != null = isian aksen; pil terpilih = tertahan cekung.
 *  [selected] != null = kunci terpilih-tunggal (semantik selectable); [selectedRecessed] true =
 *  terpilih tampak cekung (pil preset: "tertekan"), false = terpilih tampak timbul (tab: "terangkat").
 *  [enamel] != null = isian berwarna bergradasi (tombol utama, pil terpilih). Area sentuh diperluas
 *  oleh [touchPad] DI LUAR visual. Dipakai HANYA saat `depth != null` (pemanggil menjaga cabang lama). */
@Composable
private fun DepthKeyBox(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    selected: Boolean?,
    role: Role,
    kind: DepthKeyShape,
    enamel: Color?,
    selectedRecessed: Boolean,
    rest: DepthRest,
    contentColor: Color,
    minWidth: Dp,
    minHeight: Dp,
    contentPadding: PaddingValues,
    touchPad: PaddingValues,
    spacing: Dp,
    liftTint: Color? = null,
    content: @Composable RowScope.() -> Unit
) {
    val depth = LocalSkeuTokens.current.depth ?: return
    val shape: Shape = when (kind) {
        DepthKeyShape.Chamfer -> depthCornerShape(depth, depth.keyCorner)
        // Batch 225: chip preset mengikuti `DepthStyle.chipShape` tiap tema (null = pil penuh, Midnight Glass).
        DepthKeyShape.Pill -> depth.chipShape ?: RoundedCornerShape(50)
        DepthKeyShape.Circle -> depth.iconShape ?: CircleShape
    }.let { base ->
        if (LocalSkeuTokens.current.isObsidian && kind == DepthKeyShape.Chamfer) {
            if (enamel != null) ObsidianKeyShape else ObsidianHexShape
        } else {
            base
        }
    }
    val obsidianKey = LocalSkeuTokens.current.isObsidian && kind == DepthKeyShape.Chamfer
    val pineKey = LocalSkeuTokens.current.isPine && kind != DepthKeyShape.Circle
    val auroraKey = LocalSkeuTokens.current.isAurora && kind == DepthKeyShape.Chamfer
    val baseRelief = LocalReliefTokens.current
    val relief = remember(baseRelief, liftTint) { if (liftTint == null) baseRelief else baseRelief.liftedBy(liftTint) }
    val interactionSource = remember { MutableInteractionSource() }
    // State TIDAK didelegasikan: `pressedState.value` dibaca HANYA di fase gambar (`reliefPush`), jadi menekan tak merekomposisi.
    val pressedState = interactionSource.collectIsPressedAsState()
    val active = selected == true
    val held = active && selectedRecessed
    val flat = rest == DepthRest.Flat && !active && !pressedState.value
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.38f)
            .then(
                if (selected != null) {
                    Modifier.selectable(
                        selected = selected,
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = enabled,
                        role = role,
                        onClick = onClick
                    )
                } else {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = enabled,
                        role = role,
                        onClick = onClick
                    )
                }
            )
            .padding(touchPad),
        propagateMinConstraints = true
    ) {
        Row(
            modifier = Modifier
                .defaultMinSize(minWidth = minWidth, minHeight = minHeight)
                .then(
                    if (flat) {
                        Modifier
                    } else {
                        // Batch 389: dekorasi ada DI DALAM `drawContent()` milik reliefPush, jadi ikut bergeser (3 dp) saat ditekan; dipanggang sekali per ukuran.
                        Modifier
                            .reliefPush(relief, shape, pressedState, accent = enamel != null, held = held)
                            .clip(shape)
                            // Muka tombol tema bergambar menutup penuh pelat di bawahnya, jadi pelatnya tak digambar.
                            .then(
                                if (enamel != null && (obsidianKey || pineKey)) {
                                    Modifier
                                } else {
                                    Modifier.depthPlateSurface(depth, depth.keyCorner, if (kind == DepthKeyShape.Chamfer) DepthPartsRelief else DepthPartsGrain)
                                }
                            )
                            .then(if (obsidianKey) Modifier.obsidianKeyFace(primary = enamel != null) else Modifier)
                            .then(if (auroraKey && enamel != null) Modifier.auroraKeyFace() else Modifier)
                            .then(if (pineKey && enamel != null) Modifier.pineKeyFace() else Modifier)
                    }
                )
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally)
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                ProvideTextStyle(MaterialTheme.typography.labelLarge) { content() }
            }
        }
    }
}

/** Tombol utama (isian enamel burgundy). `depth == null` → `Button` Material lama persis. */
@Composable
internal fun SkeuButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    if (LocalSkeuTokens.current.depth == null) {
        Button(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
        return
    }
    DepthKeyBox(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        selected = null,
        role = Role.Button,
        kind = DepthKeyShape.Chamfer,
        enamel = MaterialTheme.colorScheme.primary,
        selectedRecessed = false,
        rest = DepthRest.Raised,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        minWidth = 58.dp,
        minHeight = 40.dp,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        touchPad = PaddingValues(vertical = 4.dp),
        spacing = 0.dp,
        content = content
    )
}

/** B502: kunci yang harus menonjol di atas kartu sewarna: muka, rim, dan dinding ekstrusi diberi semburat [tint]. */
private fun ReliefTokens.liftedBy(tint: Color): ReliefTokens = copy(
    raisedBg = lerp(raisedBg, tint, 0.20f),
    rimLight = lerp(rimLight, tint, 0.55f),
    extrude1 = lerp(extrude1, tint, 0.45f),
    extrude2 = lerp(extrude2, tint, 0.32f),
    extrude3 = lerp(extrude3, tint, 0.20f)
)

/** Tombol sekunder (kunci timbul bersemburat aksen; label diterangkan agar terbaca di permukaan pelat). */
@Composable
internal fun SkeuOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    // Batch 288: bawaan = nilai lama (24dp/8dp, sama dgn `ButtonDefaults.ContentPadding`); tombol sempit
    // berlabel pendek (mis. "15 mnt" dalam grid 3 kolom) boleh memperkecil agar label tidak terpecah.
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit
) {
    val depth = LocalSkeuTokens.current.depth
    if (depth == null) {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            contentPadding = contentPadding,
            content = content
        )
        return
    }
    DepthKeyBox(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        selected = null,
        role = Role.Button,
        kind = DepthKeyShape.Chamfer,
        enamel = null,
        selectedRecessed = false,
        rest = DepthRest.Raised,
        contentColor = if (LocalSkeuTokens.current.isObsidian) {
            Color(0xFFCFC8FF)
        } else {
            lerp(MaterialTheme.colorScheme.primary, LocalReliefTokens.current.accentRim, 0.30f)
        },
        minWidth = 58.dp,
        minHeight = 40.dp,
        contentPadding = contentPadding,
        touchPad = PaddingValues(vertical = 4.dp),
        spacing = 0.dp,
        liftTint = MaterialTheme.colorScheme.primary,
        content = content
    )
}

/** Tombol teks (kunci timbul kecil). */
@Composable
internal fun SkeuTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val depth = LocalSkeuTokens.current.depth
    if (depth == null) {
        TextButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
        return
    }
    DepthKeyBox(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        selected = null,
        role = Role.Button,
        kind = DepthKeyShape.Chamfer,
        enamel = null,
        selectedRecessed = false,
        rest = DepthRest.Raised,
        contentColor = lerp(MaterialTheme.colorScheme.primary, LocalReliefTokens.current.accentRim, 0.30f),
        minWidth = 48.dp,
        minHeight = 40.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        touchPad = PaddingValues(vertical = 4.dp),
        spacing = 0.dp,
        content = content
    )
}

/** Tombol ikon (kunci bundar timbul 40dp, area sentuh 48dp). */
@Composable
internal fun SkeuIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    if (LocalSkeuTokens.current.depth == null) {
        IconButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
        return
    }
    DepthKeyBox(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        selected = null,
        role = Role.Button,
        kind = DepthKeyShape.Circle,
        enamel = null,
        selectedRecessed = false,
        rest = DepthRest.Raised,
        contentColor = LocalContentColor.current,
        minWidth = 40.dp,
        minHeight = 40.dp,
        contentPadding = PaddingValues(8.dp),
        touchPad = PaddingValues(4.dp),
        spacing = 0.dp,
        content = { content() }
    )
}

/** Pil "Preset Cepat". `depth == null` (5 tema lain) → memanggil [legacy] (FilterChip/AssistChip
 *  apa adanya dari pemanggil, 0 perubahan). `depth != null` → pil fisik: [selected] = cekung enamel
 *  burgundy; ditekan = cekung sesaat; diam = timbul. */
@Composable
internal fun SkeuPresetPill(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    labelColor: Color? = null,
    legacy: @Composable () -> Unit
) {
    val tokens = LocalSkeuTokens.current
    if (tokens.depth == null) {
        legacy()
        return
    }
    val textColor = if (selected) Color.White else (labelColor ?: tokens.mutedText)
    DepthKeyBox(
        onClick = onClick,
        modifier = modifier,
        enabled = true,
        selected = selected,
        role = Role.RadioButton,
        kind = DepthKeyShape.Pill,
        enamel = if (selected) MaterialTheme.colorScheme.primary else null,
        selectedRecessed = true,
        rest = DepthRest.Raised,
        contentColor = textColor,
        minWidth = 0.dp,
        minHeight = 32.dp,
        // Batch 428: ikon akhiran membawa target sentuh 48 dp sendiri, jadi pil tak menambah padding vertikal/akhir.
        contentPadding = if (trailingIcon == null) PaddingValues(horizontal = 14.dp, vertical = 6.dp) else PaddingValues(start = 14.dp),
        // Batch 433: tampak tetap 32 dp, area sentuh 48 dp. Pil berikon akhiran sudah 48 dp dari ikonnya.
        touchPad = if (trailingIcon == null) PaddingValues(vertical = 8.dp) else PaddingValues(0.dp),
        spacing = 6.dp
    ) {
        // Batch 433: keadaan terpilih = warna + cekung + centang (tidak hanya warna). Dibacakan lewat semantik `selected`.
        if (leadingIcon != null) {
            leadingIcon()
        } else if (selected) {
            Icon(Icons.Filled.Done, contentDescription = null, tint = textColor, modifier = Modifier.size(16.dp))
        }
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = textColor)
        if (trailingIcon != null) trailingIcon()
    }
}

/** Gerak pill tab saat PINDAH TAB (tap / lepas drag). B192: tween ease-out TANPA overshoot (langsung
 *  bergerak cepat di frame pertama, lalu mengerem pelan di ujung). Spring teredam kritis B191 (stiffness 100)
 *  mulai dari kecepatan NOL sehingga ~50 ms pertama nyaris diam = terasa delay saat tap. Satuan nilai =
 *  "indeks tab" kontinu (0f..n-1f), jadi tak bergantung lebar layar. */
private val DepthTabEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

/** B193: durasi glide sebanding jarak tempuh (dlm "indeks tab"): 1 tab = 380 ms, 2 tab = 460 ms, sisa jarak kecil
 *  (mis. lepas drag dekat tab) = lebih singkat tapi tak kurang dari 300 ms — lompat 2 tab tak terasa kebut-kebutan. */
private fun depthTabSettleMs(distance: Float): Int = (300f + 80f * distance).roundToInt().coerceIn(300, 540)

/** Pill mengikuti jari SAAT DRAG: spring sangat kaku (teredam kritis) = nyaris 1:1 (B192: stiffness 1200 ->
 *  4000; tertinggal jari saat geser pelan jauh lebih kecil), tetap menghaluskan lompatan awal. */
private val DepthTabFollowSpec = spring<Float>(dampingRatio = 1f, stiffness = 4000f, visibilityThreshold = 0.002f)

/** Getar SELURUH app (B195 bilah tab, B196 migrasi semua). `performHapticFeedback` Compose (LongPress/CLOCK_TICK)
 *  DIABAIKAN sistem bila setelan "umpan balik sentuh" HP mati / tak didukung (B193-B194 = nol getar di HP user).
 *  Di sini getar dikirim LANGSUNG ke `Vibrator` (efek bawaan sistem `EFFECT_CLICK` = [tick], `EFFECT_HEAVY_CLICK` =
 *  [click]; butuh izin normal `VIBRATE`, otomatis diberikan). Implementasi [HapticFeedback] SAMA dgn Compose, jadi
 *  semua pemanggilan `haptics.performHapticFeedback(HapticFeedbackType.LongPress)` yg sudah ada tak berubah:
 *  `TextHandleMove` -> [tick], selain itu -> [click]. Jeda minimum 30 ms antar getar. Tanpa motor getar / API < 29
 *  -> jatuh ke haptic Compose. Dapatkan lewat [rememberAppHaptics]; JANGAN pakai `LocalHapticFeedback.current` langsung. */
internal class AppHaptics(context: Context, private val fallback: HapticFeedback) : HapticFeedback {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
    private var lastPlayedMs = 0L

    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
        if (hapticFeedbackType == HapticFeedbackType.TextHandleMove) tick() else click()
    }

    /** Ringan: pill tab melewati batas tab saat drag. */
    fun tick() = play(strong = false)

    /** Berat: ketukan/aksi (tombol, switch, akhir drag slider, pindah tab). */
    fun click() = play(strong = true)

    private fun play(strong: Boolean) {
        val now = SystemClock.uptimeMillis()
        if (now - lastPlayedMs < AppHapticMinGapMs) return
        lastPlayedMs = now
        val motor = vibrator
        if (motor != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && motor.hasVibrator()) {
            val effect = if (strong) VibrationEffect.EFFECT_HEAVY_CLICK else VibrationEffect.EFFECT_CLICK
            motor.vibrate(VibrationEffect.createPredefined(effect))
        } else {
            fallback.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
}

private const val AppHapticMinGapMs = 30L

/** Satu [AppHaptics] per pemanggil komposisi (pengganti `LocalHapticFeedback.current`). */
@Composable
internal fun rememberAppHaptics(): AppHaptics {
    val appContext = LocalContext.current.applicationContext
    val composeHaptics = LocalHapticFeedback.current
    return remember(appContext, composeHaptics) { AppHaptics(appContext, composeHaptics) }
}

/** Tinggi minimum satu tab (sama dgn kunci tab B184-B190). */
private val DepthTabMinHeight = 48.dp

/** Proyeksi kecepatan lepas-jari (detik) utk memilih tab tujuan saat drag dilepas (flick pendek tetap pindah tab). */
private const val DepthTabFlingProjectionSec = 0.12f

/** Batch 424: pembungkus stabil label bilah tab (`List` mentah membuat [SkeuTabBar] tak bisa di-skip). */
@Immutable
internal data class SkeuTabLabels(val items: List<String>)

private const val TAB_LABEL_MIN_SCALE = 0.7f
private const val TAB_LABEL_SCALE_STEP = 0.06f

/** Satu baris label tab. Dipakai DUA kali dgn tata letak IDENTIK (lapisan warna redup + lapisan warna aktif) agar
 *  reveal ber-clip pas sampai ke piksel. [interactive] = true HANYA utk lapisan redup (semantik Tab utk TalkBack);
 *  lapisan aktif disembunyikan dari semantik supaya tidak terbaca ganda. Sentuhan ditangani bilah, bukan sel. */
@Composable
private fun DepthTabLabelRow(
    labels: SkeuTabLabels,
    color: Color,
    selectedIndex: Int,
    interactive: Boolean,
    onSelect: (Int) -> Unit,
    fit: MutableFloatState,
    modifier: Modifier = Modifier
) {
    // Batch 465: huruf terangkat 1 dp (bayangan tegas, blur 0) supaya label menempel pada permukaan 3D.
    val drop = with(LocalDensity.current) { 1.dp.toPx() }
    val emboss = remember(drop) { androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.75f), Offset(0f, drop), 0f) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (interactive) Modifier else Modifier.clearAndSetSemantics { })
    ) {
        labels.items.forEachIndexed { index, label ->
            val isSel = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (interactive) {
                            Modifier.semantics(mergeDescendants = true) {
                                role = Role.Tab
                                selected = isSel
                                onClick {
                                    onSelect(index)
                                    true
                                }
                            }
                        } else {
                            Modifier
                        }
                    )
                    .heightIn(min = DepthTabMinHeight)
                    // Batch 354: >3 tab (tab Izin) = padding sempit + huruf labelMedium agar 4 label muat tanpa terpotong; 3 tab = persis seperti sebelumnya.
                    .padding(horizontal = if (labels.items.size > 3) 4.dp else 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                val base = if (labels.items.size > 3) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge
                val scale = fit.floatValue
                // Batch 480 (screenshot HP: "Tampila / n"): huruf diperkecil bertahap sampai kata utuh; batas bawah 0,7 lalu baru membungkus.
                val sized = if (scale < 1f) base.copy(fontSize = base.fontSize * scale, letterSpacing = 0.sp) else base
                Text(
                    text = label,
                    style = sized.copy(shadow = emboss),
                    onTextLayout = { result ->
                        val maxLines = if (label.contains(' ')) 2 else 1
                        if (result.lineCount > maxLines && fit.floatValue > TAB_LABEL_MIN_SCALE) fit.floatValue -= TAB_LABEL_SCALE_STEP
                    },
                    fontWeight = FontWeight.ExtraBold,
                    color = color,
                    // Batch 435: di font besar label membungkus, bukan terpotong.
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Menggambar konten HANYA di dalam ([inside] = true) atau HANYA di luar ([inside] = false) bentuk [shape] seukuran
 *  satu slot tab yang digeser ke `position() * lebarSlot`. Dipakai utk reveal warna: label aktif (di dalam pill)
 *  dan label redup (di luar pill) berbagi tepi clip yang sama -> warna berganti persis di tepi pill yang bergerak
 *  (seperti video referensi). Path di-cache per ukuran; posisi dibaca di fase gambar (0 rekomposisi per frame). */
private fun Modifier.depthTabReveal(
    shape: Shape,
    count: Int,
    inside: Boolean,
    position: () -> Float
): Modifier = this.drawWithCache {
    val slot = (size.width / count).roundToInt().toFloat()
    val path = shape.createOutline(Size(slot, size.height), layoutDirection, this).toDepthPath()
    val op = if (inside) ClipOp.Intersect else ClipOp.Difference
    onDrawWithContent {
        val x = position() * slot
        withTransform({
            translate(x, 0f)
            clipPath(path, op)
            translate(-x, 0f)
        }) {
            this@onDrawWithContent.drawContent()
        }
    }
}

/** Bilah tab fisik: palung CEKUNG berisi SATU kunci timbul (pill) yang MELUNCUR antar tab (spring, tanpa overshoot)
 *  dan bisa DI-DRAG mengikuti jari; warna label berganti lewat clip di tepi pill (B191, mengikuti video referensi
 *  user). Berlaku di SEMUA tema berkedalaman fisik (`depth != null` = keenam tema sejak B187); bentuk pill = kapsul
 *  (Batch 522). Tap = pilih tab di titik sentuh; geser horizontal = pill ikut jari, lepas -> snap ke tab
 *  terdekat (+ proyeksi kecepatan); geser vertikal diserahkan ke scroll halaman. `depth == null` -> [legacy]
 *  (ScrollableTabRow lama apa adanya). */
@Composable
internal fun SkeuTabBar(
    labels: SkeuTabLabels,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    legacy: @Composable () -> Unit
) {
    val tokens = LocalSkeuTokens.current
    val depth = tokens.depth
    if (depth == null) {
        legacy()
        return
    }
    // Batch 522: rel kapsul penuh di semua tema (radius selalu sepusat).
    val trough = RoundedCornerShape(percent = 50)
    val keyShape = trough
    val count = labels.items.size.coerceAtLeast(1)
    val scope = rememberCoroutineScope()
    val haptics = rememberAppHaptics()
    val position = remember { Animatable(selectedIndex.toFloat()) }
    val latestOnSelect by rememberUpdatedState(onSelect)
    val latestSelected by rememberUpdatedState(selectedIndex)
    // true selama jari menyeret pill: LaunchedEffect di bawah TIDAK boleh menimpa posisi drag.
    val draggingFlag = remember { BooleanArray(1) }
    // B192: tujuan glide yang SUDAH diminta langsung di event sentuh (tanpa menunggu rekomposisi + LaunchedEffect
    // = 1 frame lebih cepat). LaunchedEffect hanya animasi bila tujuannya BEDA (pindah tab dari luar bilah).
    val glideTarget = remember { FloatArray(1) { selectedIndex.toFloat() } }
    fun glideTo(target: Float) {
        glideTarget[0] = target
        val ms = depthTabSettleMs(abs(target - position.value))
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            position.animateTo(target, tween<Float>(durationMillis = ms, easing = DepthTabEasing))
        }
    }
    LaunchedEffect(selectedIndex) {
        if (!draggingFlag[0] && glideTarget[0] != selectedIndex.toFloat()) {
            glideTarget[0] = selectedIndex.toFloat()
            val ms = depthTabSettleMs(abs(selectedIndex - position.value))
            position.animateTo(selectedIndex.toFloat(), tween<Float>(durationMillis = ms, easing = DepthTabEasing))
        }
    }
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val fontScale = LocalDensity.current.fontScale
    val typography = MaterialTheme.typography
    val labelFit = remember(labels, screenWidth, fontScale, typography) { mutableFloatStateOf(1f) }
    // Batch 463 (koreksi user: dulu terbalik): bilah = lempeng timbul relief; tab TERPILIH = sumur cekung yang meluncur.
    // Kontrak gestur/glide B191-B195 TIDAK berubah, hanya lapisan visual.
    val baseRelief = LocalReliefTokens.current
    val relief = remember(baseRelief, tokens.isObsidian) { if (tokens.isObsidian) baseRelief.copy(accent = ObsidianEmber) else baseRelief }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            // Batch 465: ruang bawah untuk dinding + bayangan kontak cembung.
            .padding(bottom = 14.dp)
            .reliefConvex(relief, trough)
            .clip(trough)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .selectableGroup()
                .pointerInput(count) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val downTaken = down.isConsumed // Batch 477: sentuhan penghenti gulir bukan ketukan tab
                        val slotW = size.width.toFloat() / count
                        if (slotW <= 0f) return@awaitEachGesture
                        val maxUnit = (count - 1).toFloat()
                        val tracker = VelocityTracker()
                        var decided = false
                        var dragging = false
                        // B193: tab terdekat dari pill; berganti saat pill melewati batas tab = 1 haptic (B194: LongPress spt seluruh app).
                        var tickSlot = position.value.roundToInt()
                        try {
                            while (true) {
                                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                                if (change == null || !change.pressed) {
                                    // Batch 476: lepas yang sudah dikonsumsi = gestur DIBATALKAN sistem (mis. Kembali dari tepi layar) atau
                                    // direbut pihak lain -> jangan pindah tab; `finally` mengembalikan pill bila sedang digeser.
                                    if (change == null || change.isConsumed) return@awaitEachGesture
                                    if (dragging) {
                                        draggingFlag[0] = false
                                        val vUnits = (tracker.calculateVelocity().x / slotW).coerceIn(-6f, 6f)
                                        val target = (position.value + vUnits * DepthTabFlingProjectionSec)
                                            .roundToInt()
                                            .coerceIn(0, count - 1)
                                        glideTo(target.toFloat())
                                        // B194: tab tujuan beda dari tik terakhir (mis. flick pendek) = tik penutup.
                                        if (target != tickSlot) haptics.click()
                                        if (target != latestSelected) latestOnSelect(target)
                                    } else if (!decided && !downTaken) {
                                        val index = (down.position.x / slotW).toInt().coerceIn(0, count - 1)
                                        if (index != latestSelected) {
                                            glideTo(index.toFloat())
                                            haptics.click()
                                            latestOnSelect(index)
                                        }
                                    }
                                    return@awaitEachGesture
                                }
                                // B192: ambang keputusan drag = setengah touchSlop (zona mati awal lebih pendek).
                                val slop = viewConfiguration.touchSlop * 0.5f
                                if (!decided && (change.position - down.position).getDistance() >= slop) {
                                    decided = true
                                    val delta = change.position - down.position
                                    if (abs(delta.x) <= abs(delta.y)) return@awaitEachGesture
                                    dragging = true
                                    draggingFlag[0] = true
                                    glideTarget[0] = Float.NaN
                                    tracker.addPosition(down.uptimeMillis, down.position)
                                }
                                if (dragging) {
                                    change.consume()
                                    tracker.addPosition(change.uptimeMillis, change.position)
                                    val target = (change.position.x / slotW - 0.5f).coerceIn(0f, maxUnit)
                                    val slot = target.roundToInt()
                                    if (slot != tickSlot) {
                                        tickSlot = slot
                                        haptics.tick()
                                    }
                                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                        position.animateTo(target, DepthTabFollowSpec)
                                    }
                                }
                            }
                        } finally {
                            // gestur dibatalkan di tengah drag: lepas kunci & kembalikan pill ke tab terpilih.
                            if (draggingFlag[0]) {
                                draggingFlag[0] = false
                                glideTo(latestSelected.toFloat())
                            }
                        }
                    }
                }
        ) {
            // 1) pill cekung (tab terpilih) — meluncur; berada DI BAWAH kedua lapisan label.
            Box(Modifier.matchParentSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(1f / count)
                        .fillMaxHeight()
                        .graphicsLayer { translationX = position.value * size.width }
                        .reliefConcave(relief, keyShape)
                )
            }
            // 2) label redup, digambar HANYA di luar pill.
            DepthTabLabelRow(
                labels = labels,
                // Batch 467: diterangkan agar terbaca di bahu bilah yang berkilap.
                color = lerp(tokens.mutedText, Color.White, 0.45f),
                selectedIndex = selectedIndex,
                interactive = true,
                onSelect = { latestOnSelect(it) },
                fit = labelFit,
                modifier = Modifier.depthTabReveal(keyShape, count, inside = false) { position.value }
            )
            // 3) label aktif (primary), digambar HANYA di dalam pill.
            DepthTabLabelRow(
                labels = labels,
                color = if (tokens.isObsidian) ObsidianHot else MaterialTheme.colorScheme.primary,
                selectedIndex = selectedIndex,
                interactive = false,
                onSelect = { },
                fit = labelFit,
                // Batch 523: label aktif ikut turun ke dalam sumur (klip pil tetap di tempat).
                modifier = Modifier.depthTabReveal(keyShape, count, inside = true) { position.value }.offset(y = 1.dp)
            )
        }
    }
}

/** Batch 426: sheet/dialog = jendela TERPISAH; tanpa ini frame-nya (mis. saat menggeser slider) tak masuk bagian "frame UI" ekspor log. */
@Composable
private fun TrackDialogWindowFrames() {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        DisposableEffect(window) {
            val listener = FrameStats.attach(window, sheet = true)
            onDispose { FrameStats.detach(window, listener) }
        }
    }
}

/** Dialog fisik: `depth == null` → `AlertDialog` Material lama persis; `depth != null` → lempeng timbul mesin relief
 *  (bentuk sudut tema, B187; Batch 383 Fase 5: bibir terang + ekstrusi padat, tanpa bayangan jatuh/butiran/alur ukir). */
@Composable
internal fun SkeuAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null
) {
    val depth = LocalSkeuTokens.current.depth
    val trackedConfirm: @Composable () -> Unit = {
        TrackDialogWindowFrames()
        confirmButton()
    }
    if (depth == null) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = trackedConfirm,
            dismissButton = dismissButton,
            title = title,
            text = text
        )
        return
    }
    // Batch 383 (Fase 5 relief): lempeng timbul relief. Jendela dialog seukuran isi, jadi ekstrusi 5 dp kanan-bawah diberi ruang lewat
    // padding (di luar jendela akan terpotong) dan permukaan Material dibuat transparan supaya muka lempeng relief yang terlihat.
    val dialogShape = depthCornerShape(depth, depth.panelCorner)
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = trackedConfirm,
        modifier = Modifier
            .padding(end = 5.dp, bottom = 5.dp)
            .reliefRaised(LocalReliefTokens.current, dialogShape)
            // Batch 388: butiran + alur ukir + ornamen tema dipanggang sekali di atas muka relief (di dalam bentuk dialog).
            .clip(dialogShape)
            .depthPlateSurface(depth, depth.panelCorner, DepthPartsRelief),
        dismissButton = dismissButton,
        title = title,
        text = text,
        shape = dialogShape,
        containerColor = Color.Transparent
    )
}

/** Batch 363/365: ubin ketuk berbentuk kartu ([selected] = pilihan aktif: cekung permanen berbingkai aksen; tema tanpa kedalaman = bingkai aksen). `depth != null` -> diam = kartu timbul ([SkeuCard]); DITEKAN = langsung cekung
 *  (lantai sumur gelap + bibir + bayangan dalam, bahasa yang sama dgn pil preset/tombol). `depth == null` -> kartu biasa + skala/redup
 *  sesaat. Umpan balik dipicu `detectTapGestures.onPress` (saat jari MENYENTUH), BUKAN `clickable` yang menunda indikasi press ±100 ms
 *  di dalam induk yang bisa digulir (itu penyebab "tidak langsung merespon"). Cekung ditahan min. 110 ms supaya ketukan kilat tetap
 *  terlihat; batal otomatis bila induk mengambil alih gestur (gulir). [content] mengisi seluruh ubin (pemanggil memberi padding). */
@Composable
internal fun SkeuTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalSkeuTokens.current
    val depth = tokens.depth
    var pressed by remember { mutableStateOf(false) }
    val latestOnClick by rememberUpdatedState(onClick)
    val haptics = rememberAppHaptics()
    val shape: Shape = depth?.cardCorners?.shape ?: tokens.cardShape
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .graphicsLayer {
                if (depth == null) {
                    val sc = if (pressed) 0.96f else 1f
                    scaleX = sc
                    scaleY = sc
                }
                alpha = if (enabled) 1f else 0.6f
            }
            .then(if (selected && depth == null) Modifier.border(2.dp, primary, shape) else Modifier)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                this.selected = selected
                this.onClick { latestOnClick(); true }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        try {
                            tryAwaitRelease()
                            delay(110)
                        } finally {
                            pressed = false
                        }
                    },
                    onTap = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        latestOnClick()
                    }
                )
            }
    ) {
        if (depth != null && (pressed || selected)) {
            // Batch 370 (Fase 3): sumur relief (lantai + bibir + bayangan dalam padat); terpilih = bingkai aksen 1,5 dp di atas sumur.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .reliefRecessed(LocalReliefTokens.current, shape)
                    // Batch 388: dekorasi kartu (butiran + alur ukir + ornamen) ikut tampil di dasar sumur, dipanggang sekali.
                    .clip(shape)
                    .depthPlateSurface(depth, tokens.cardRadius, DepthPartsRelief, corners = depth.cardCorners)
                    .then(if (selected) Modifier.border(1.5.dp, primary.copy(alpha = 0.75f), shape) else Modifier),
                content = content
            )
        } else {
            SkeuCard(modifier = Modifier.fillMaxSize(), content = content)
        }
    }
}

private val LocalInBottomSheet = staticCompositionLocalOf { false }

/** Lembar bawah digambar di JENDELA UTAMA (bukan `ModalBottomSheet`, yang membuka jendela terpisah): log HP menunjukkan frame jendela sheet
 *  jauh lebih mahal di GPU daripada jendela utama (p50 ~15 ms vs ~4 ms), sehingga geser slider di lembar tertinggal dari jari. */
@Stable
private class SheetHostState {
    var panel by mutableStateOf<(@Composable () -> Unit)?>(null)
    var sheetHeight by mutableIntStateOf(0)
    var sheetShift by mutableStateOf<() -> Float>({ 0f })

    /** Batas bawah piksel yang masih terlihat di atas lembar; di bawahnya tak perlu digambar. Dibaca di fase gambar. */
    fun visibleBottom(width: Float, height: Float, maxSheetWidth: Float, corner: Float): Float =
        if (panel == null || sheetHeight == 0 || width > maxSheetWidth) height else height - sheetHeight + sheetShift() + corner
}

private val LocalSheetHost = staticCompositionLocalOf<SheetHostState?> { null }

/** Akar layar yang menampung [SkeuBottomSheet]. Selama lembar terbuka, isi di belakangnya disembunyikan dari TalkBack (perilaku modal). */
@Composable
internal fun SkeuSheetHost(content: @Composable BoxScope.() -> Unit) {
    val host = remember { SheetHostState() }
    val panel = host.panel
    Box(Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalSheetHost provides host) {
            Box(
                modifier = (if (panel != null) Modifier.fillMaxSize().clearAndSetSemantics { } else Modifier.fillMaxSize())
                    .drawWithContent {
                        val bottom = host.visibleBottom(size.width, size.height, SHEET_MAX_WIDTH.toPx(), SHEET_CORNER.toPx())
                        clipRect(bottom = bottom) { this@drawWithContent.drawContent() }
                    },
                content = content
            )
        }
        panel?.invoke()
    }
}

/** Batch 362: lembar bawah bertema (padanan [SkeuAlertDialog]): `depth == null` -> warna wadah bawaan Material; `depth != null` ->
 *  warna kanvas tangga relief (Batch 383 Fase 5; kartu isi = timbul di atasnya). Tinggi sesuai isi; bergulir hanya bila isi lebih tinggi dari
 *  layar. Tutup: ketuk latar gelap, tombol/gestur Kembali, atau tarik pegangan ke bawah. Butuh leluhur [SkeuSheetHost]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SkeuBottomSheet(
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val host = checkNotNull(LocalSheetHost.current) { "SkeuBottomSheet butuh SkeuSheetHost" }
    val locals = rememberUpdatedState(currentCompositionLocalContext)
    val latestDismiss = rememberUpdatedState(onDismissRequest)
    val body = rememberUpdatedState(content)
    DisposableEffect(host) {
        val panel: @Composable () -> Unit = {
            CompositionLocalProvider(locals.value) {
                val depth = LocalSkeuTokens.current.depth
                val container = if (depth != null) LocalReliefTokens.current.canvasBg else BottomSheetDefaults.ContainerColor
                val enter = remember { Animatable(1f) }
                val drag = remember { mutableFloatStateOf(0f) }
                val dismissDistance = with(LocalDensity.current) { SHEET_DISMISS_DRAG.toPx() }
                LaunchedEffect(Unit) { enter.animateTo(0f, tween(180)) }
                BackHandler { latestDismiss.value() }
                val scrim = BottomSheetDefaults.ScrimColor
                SideEffect { host.sheetShift = { enter.value * host.sheetHeight + drag.floatValue } }
                Box(Modifier.fillMaxSize()) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .drawBehind {
                                val bottom = host.visibleBottom(size.width, size.height, SHEET_MAX_WIDTH.toPx(), SHEET_CORNER.toPx())
                                clipRect(bottom = bottom) { drawRect(scrim) }
                            }
                            // Batch 477: hanya KETUKAN yang menutup; geseran di latar gelap tidak lagi menutup lembar.
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    val down = awaitFirstDown()
                                    val up = waitForUpOrCancellation() ?: return@awaitEachGesture
                                    if ((up.position - down.position).getDistance() < viewConfiguration.touchSlop) {
                                        up.consume()
                                        latestDismiss.value()
                                    }
                                }
                            }
                    )
                    Box(Modifier.fillMaxSize().statusBarsPadding().padding(top = 32.dp), contentAlignment = Alignment.BottomCenter) {
                        Surface(
                            modifier = Modifier
                                .widthIn(max = SHEET_MAX_WIDTH)
                                .fillMaxWidth()
                                .onSizeChanged { host.sheetHeight = it.height }
                                .graphicsLayer { translationY = enter.value * size.height + drag.floatValue },
                            shape = BottomSheetDefaults.ExpandedShape,
                            color = if (depth != null) Color.Transparent else container,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ) {
                            Column(
                                (if (depth != null) Modifier.bakedSheetFace(container, depth.rimLight) else Modifier)
                                    .navigationBarsPadding()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .draggable(
                                            state = rememberDraggableState { delta -> drag.floatValue = (drag.floatValue + delta).coerceAtLeast(0f) },
                                            orientation = Orientation.Vertical,
                                            onDragStopped = {
                                                if (drag.floatValue > dismissDistance) latestDismiss.value() else drag.floatValue = 0f
                                            }
                                        )
                                        .semantics {
                                            dismiss {
                                                latestDismiss.value()
                                                true
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    BottomSheetDefaults.DragHandle()
                                }
                                CompositionLocalProvider(LocalInBottomSheet provides true) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            // Batch 388: dekorasi dipasang SEBELUM verticalScroll (ukuran = viewport, tidak ikut bergulir) dan dipanggang sekali.
                                            .verticalScroll(rememberScrollState())
                                            .padding(start = 22.dp, end = 22.dp, bottom = 24.dp),
                                        content = body.value
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        host.panel = panel
        onDispose {
            if (host.panel === panel) {
                host.panel = null
                host.sheetHeight = 0
            }
        }
    }
}

private val SHEET_DISMISS_DRAG = 80.dp
private val SHEET_MAX_WIDTH = 640.dp
private val SHEET_CORNER = 28.dp

/** Batch 451 (permintaan user: transparan tanpa kehilangan opak): butiran dialog samar terlihat di balik kolom isian. */
private const val FIELD_CONTAINER_ALPHA = 0.82f

/** Warna kolom isian: `depth != null` → wadah = lantai sumur gelap (cekung secara tonal);
 *  selain itu = default Material persis. */
@Composable
internal fun skeuFieldColors(): TextFieldColors {
    val depth = LocalSkeuTokens.current.depth
    return if (depth == null) {
        OutlinedTextFieldDefaults.colors()
    } else {
        OutlinedTextFieldDefaults.colors(
            focusedContainerColor = depth.wellFloor.copy(alpha = FIELD_CONTAINER_ALPHA),
            unfocusedContainerColor = depth.wellFloor.copy(alpha = FIELD_CONTAINER_ALPHA)
        )
    }
}

/** Soket cekung (kotak ikon tema berkedalaman): sumur mesin relief (lantai + bibir + bayangan dalam padat, tanpa blur); [content] duduk DI ATAS lantai.
 *  Batch 368 (Fase 2): menggantikan `DepthSocket` mesin lama. */
@Composable
private fun ReliefSocket(
    modifier: Modifier,
    shape: Shape,
    content: @Composable ColumnScope.() -> Unit
) {
    val depth = LocalSkeuTokens.current.depth
    Box(modifier = Modifier.reliefRecessed(LocalReliefTokens.current, shape).depthGrainOn(depth, shape)) {
        Column(modifier = modifier, content = content)
    }
}

/** Batch 368: kekuatan tint status di atas permukaan timbul relief (kartu banner). */
private const val RELIEF_TINT_ALPHA = 0.16f

/** Batch 352 (keluhan user: "Beban render masih sangat besar sehingga memicu stuttering"; log B333 = GPU-bound): pelat kartu tema berornamen
 *  (Cosmic Orange) memuat ±50 operasi gambar (permukaan, butiran, ornamen, alur ukir, 20 facet bevel) PLUS seluruh isi kartu; GPU menjalankan semuanya
 *  ulang di TIAP frame scroll. Blok ini = klip bentuk kartu (pengganti `clip(shape)`) + layer luring (`CompositingStrategy.Offscreen`): GPU merender kartu
 *  ke satu tekstur dan hanya menempelkannya selama tak ada yang berubah di dalam kartu; hanya kartu yang isinya berubah (geser slider, ketuk chip) yang
 *  dirender ulang. Hanya dipakai bila `DepthStyle.ornament != null`; tema lain TETAP `clip(shape)` seperti sebelumnya. Bayangan jatuh ada di Box LUAR
 *  (di luar batas layer), jadi tidak terpotong. */
private fun depthPlateLayer(cardShape: Shape): GraphicsLayerScope.() -> Unit = {
    this.shape = cardShape
    this.clip = true
    this.compositingStrategy = CompositingStrategy.Offscreen
}

/** Kartu struktural — guide §2.5 mewajibkan material frosted-glass + midnight blue
 *  tint (bukan solid flat lagi), TAPI tetap "visually quiet" dibanding tactile control
 *  fisik (guide §8): tint subtle (`MidnightBlueGlassBrush`, alpha rendah), border tipis
 *  low-alpha, elevation kecil standar Compose. Tidak ada glow di sini (glow guide §9
 *  cuma buat state aktif/selected, kartu struktural bukan itu). */
@Composable
internal fun SkeuCard(
    modifier: Modifier = Modifier,
    // Batch 39: default radius sekarang baca `LocalSkeuTokens.current.cardRadius`
    // (per-varian, lihat Theme.kt) — bukan const global `SkeuCardRadius` lagi, biar
    // varian Skeuomorphism (radius lebih tegas/kecil) beneran otonom, gak numpang
    // radius iOS-glass 2 varian lain.
    radius: Dp = LocalSkeuTokens.current.cardRadius,
    content: @Composable ColumnScope.() -> Unit
) {
    // Di lembar bawah, lembarnya sudah jadi permukaan: kartu tak menggambar lempeng + pelat lagi di atasnya (hemat dua lapis).
    if (LocalInBottomSheet.current) {
        val sheetTokens = LocalSkeuTokens.current
        val light = sheetTokens.depth?.rimLight ?: MaterialTheme.colorScheme.primary
        Column(modifier = modifier.sheetCardEdge(sheetTokens.cardShape, light), content = content)
        return
    }
    val tokens = LocalSkeuTokens.current
    // Batch 112: shape SEKARANG `tokens.cardShape` (bukan `RoundedCornerShape(radius)`
    // bikin sendiri) — root cause komplain user "kartu Serene M3 masih rounded biasa"
    // adalah baris ini SEBELUMNYA 0 pernah baca shape ASLI varian (cuma radius Dp),
    // jadi cut-corner Serene M3 gak pernah ke-render di kartu manapun. 4 varian lama
    // (`cardShape` = `RoundedCornerShape(cardRadius-nya)`) 0 perubahan visual — CUMA
    // kalau caller override `radius` custom (bukan default), shape tetap fallback ke
    // `RoundedCornerShape(radius)` biar override itu tidak diam-diam diabaikan.
    // Batch 217: tema berprofil kedalaman dgn `cardCorners` (Neumorphism "leaf") memakai bentuk per-pojok
    // untuk kartu normal; kotak ikon (radius override) & tema lain TIDAK terpengaruh.
    val leaf = if (radius == tokens.cardRadius) tokens.depth?.cardCorners else null
    val shape = when {
        leaf != null -> leaf.shape
        radius == tokens.cardRadius -> tokens.cardShape
        else -> RoundedCornerShape(radius)
    }
    // Batch 180: mesin kedalaman fisik (Old Money). Kartu normal = pelat TIMBUL (bayangan jatuh
    // Gaussian + permukaan lebih terang dari latar + bevel facet + grain); kotak ikon (radius !=
    // cardRadius) = soket CEKUNG. 5 varian lain `depth == null` → lanjut ke kode lama di bawah.
    val depth = tokens.depth
    if (depth != null) {
        // Batch 352: tema berornamen = pelat di-cache sebagai satu tekstur GPU (lihat [depthPlateLayer]); tema lain tak berubah.
        val plateLayer = if (depth.ornament != null) remember(shape) { depthPlateLayer(shape) } else null
        if (radius != tokens.cardRadius) {
            ReliefSocket(modifier, shape, content)
        } else {
            // Batch 368 (Fase 2 relief): pelat = lempeng timbul mesin relief (ekstrusi padat 5 dp DI LUAR kanan-bawah, tidak di-clip);
            // klip/layer hanya membungkus ISI (ornamen tema berornamen tetap di atas permukaan relief).
            Box(modifier = Modifier.reliefRaised(LocalReliefTokens.current, shape)) {
                Column(
                    modifier = modifier
                        // Batch 430: di lembar bawah isi kartu berubah tiap tick slider, jadi layer luring dirender ulang terus -> pakai klip biasa.
                        .then(if (plateLayer != null && !LocalInBottomSheet.current) Modifier.graphicsLayer(plateLayer) else Modifier.clip(shape))
                        .depthPlateSurface(depth, tokens.cardRadius, DepthPartsRelief, corners = leaf),
                    content = content
                )
            }
        }
        return
    }
    // Batch 36: fill/border/elevation sekarang datang dari `LocalSkeuTokens.current`
    // (Theme.kt) — AMOLED Glass tetap frosted-glass tint (persis sebelumnya), Radical
    // Literal Skeuomorphism jadi raised-bevel surface (guide §5 "Raised object").
    // 1 kode komponen, 5 tema, TANPA duplikasi/percabangan when() di sini.
    // Batch 47: outer Box TANPA `modifier` (`modifier` caller tetap di Column persis
    // posisi lama — supaya sizing/layout existing callers TIDAK berubah sama sekali),
    // cuma wadah buat 2 layer dual-shadow opsional di belakang konten.
    Box {
        SkeuDualDirectionalShadow(tokens, shape, tokens.cardElevation)
        Column(
            modifier = modifier
                .shadow(elevation = tokens.cardElevation, shape = shape, clip = false)
                .clip(shape)
                .background(tokens.cardBrush)
                // Batch 37: layer sheen kaca KEDUA di atas base glass — pojok kiri-atas
                // konsentrasi terang lalu transparan penuh (readability aman, gak nutup
                // teks). Ini yang bikin kartu kebaca sebagai KACA, bukan cuma kartu
                // gelap solid berwarna biru.
                .background(tokens.specularBrush)
                .border(1.dp, tokens.cardBorderBrush, shape),
            content = content
        )
    }
}

/** Varian tinted buat banner info/warning — glass base yang sama dengan SkeuCard,
 *  di-blend tambahan ke warna semantik (error/primary) biar tetap dibaca sebagai
 *  status, bukan solid flat mentah. */
@Composable
internal fun SkeuTintedCard(
    modifier: Modifier = Modifier,
    tint: Color,
    // Batch 478: true = kontainer jangkar utama (satu per layar); tema dgn `anchorShape` memberinya siluet khas.
    anchor: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalSkeuTokens.current
    // Batch 112: shape sekarang `tokens.cardShape` (bukan `RoundedCornerShape`
    // bikin sendiri) — sama fix root-cause seperti `SkeuCard` di atas, 0 param
    // override radius di fungsi ini jadi langsung pakai token, tanpa fallback.
    // Batch 217: kartu status memakai pojok KEBALIKAN kartu biasa bila tema menyediakannya (Neumorphism).
    val leaf = tokens.depth?.tintedCardCorners
    val anchorShape = if (anchor) tokens.depth?.anchorShape else null
    val shape = anchorShape ?: leaf?.shape ?: tokens.cardShape
    val blended = lerp(tokens.baseSurface, tint, 0.22f)
    // Batch 180: pelat timbul bertint (banner status) — permukaan = warna pelat Old Money yang
    // digeser ke tint, sorot facet digeser ke warna status; bukan lagi gradien lebih gelap dari
    // kartu biasa.
    val depth = tokens.depth
    if (depth != null) {
        // Batch 352: sama seperti [SkeuCard] — tema berornamen = pelat di-cache sebagai satu tekstur GPU.
        val plateLayer = if (depth.ornament != null) remember(shape) { depthPlateLayer(shape) } else null
        // Batch 368 (Fase 2 relief): lempeng timbul mesin relief + lapisan tint status (alpha rendah, tangga luminansi tetap terbaca).
        Box(modifier = Modifier.reliefRaised(LocalReliefTokens.current, shape)) {
            Column(
                modifier = modifier
                    .then(if (plateLayer != null) Modifier.graphicsLayer(plateLayer) else Modifier.clip(shape))
                    .background(tint.copy(alpha = RELIEF_TINT_ALPHA))
                    .depthPlateSurface(depth, tokens.cardRadius, DepthPartsRelief, tint, corners = leaf),
                content = content
            )
        }
        return
    }
    // Batch 357: gradien di-remember (sebelumnya `Brush` + `listOf` baru tiap rekomposisi).
    val tintBrush = remember(blended, tokens.elevatedSurface) {
        Brush.linearGradient(listOf(blended, tokens.elevatedSurface))
    }
    Box {
        SkeuDualDirectionalShadow(tokens, shape, tokens.cardElevation + 1.dp)
        Column(
            modifier = modifier
                .shadow(elevation = tokens.cardElevation + 1.dp, shape = shape, clip = false)
                .clip(shape)
                .background(tintBrush)
                .background(tokens.specularBrush)
                .border(1.dp, tint.copy(alpha = 0.4f), shape),
            content = content
        )
    }
}

/** Batch 289: snackbar bertema. Sebelumnya `SnackbarHost` memakai `Snackbar` Material bawaan (permukaan
 *  `inverseSurface` = putih polos di tema gelap) yang sama sekali tidak mencerminkan tema terpilih.
 *  Kini = [SkeuTintedCard] (pelat tema: bentuk sudut, kedalaman/bevel/bayangan, tint warna utama tema) dengan
 *  teks `onSurface` + tipografi tema; aksi (bila ada) = [SkeuTextButton]. Tanpa logika per-tema di sini — semua
 *  datang dari `LocalSkeuTokens`/`MaterialTheme`, jadi 6 tema otomatis ikut. Durasi, antrean, a11y (live region +
 *  dismiss) tetap diurus `SnackbarHost`. */
@Composable
internal fun SkeuSnackbar(data: SnackbarData, modifier: Modifier = Modifier) {
    // Lebar maks 600dp (sama dgn batas kolom isi layar) supaya di tablet/lanskap tidak melebar seluruh layar.
    SkeuTintedCard(modifier = modifier.widthIn(max = 600.dp).fillMaxWidth(), tint = MaterialTheme.colorScheme.primary) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = data.visuals.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            val actionLabel = data.visuals.actionLabel
            if (actionLabel != null) {
                SkeuTextButton(onClick = { data.performAction() }) { Text(actionLabel) }
            }
        }
    }
}

/** Batch 398: apakah font sistem HP merender `◈`? Diperiksa SEKALI lewat `Paint.hasGlyph`; bila tidak, penanda dilewati (tanpa pengganti, tanpa tofu). */
@Composable
private fun rememberItemMarkerSupported(): Boolean = remember { android.graphics.Paint().hasGlyph("◈") }

/** Batch 419 (Aurora Borealis Fase 4, penanda `❖` Sekunder): awalan teks deskripsi sekunder pada baris layar tujuan yang bisa digulir (baris izin). Tema HUD + glyph ada = `❖ `
 *  (glyph + 1 spasi, tanpa elemen tata letak baru; panjang teks hanya bertambah 2 karakter dan layar tujuan memang menggulir); selain itu string kosong = teks PERSIS seperti sebelumnya. */
@Composable
internal fun borealSecondaryPrefix(): String {
    val hud = LocalSkeuTokens.current.depth?.ornament?.kind == DepthOrnamentKind.HUD
    val glyphOk = remember(hud) { hud && android.graphics.Paint().hasGlyph("❖") }
    return if (glyphOk) "❖ " else ""
}

@Composable
internal fun SectionLabel(
    text: String,
    // Batch 293: opsional (bawaan = tanpa tambahan, pemakai lain tidak berubah); dipakai layar utama untuk memberi
    // jarak ekstra di ATAS label supaya label lebih dekat ke isinya daripada ke elemen sebelumnya.
    // Batch 295: dipindah ke posisi parameter opsional PERTAMA (lint `ModifierParameter`, run 91). Aman: tak satu pun
    // pemanggil memberi `accentColor` (semua hanya `text`, layar utama + `modifier` bernama).
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    // Batch 349: tema berornamen (Cosmic Orange) = label + garis hias memudar; tema lain = Text polos PERSIS seperti sebelumnya.
    val ornament = LocalSkeuTokens.current.depth?.ornament
    if (ornament == null) {
        Text(
            text.uppercase(),
            fontSize = 12.sp,
            color = accentColor,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = modifier.padding(start = 4.dp, bottom = 4.dp)
        )
    } else {
        Row(modifier = modifier.padding(start = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            // Batch 398 (Aurora Borealis Fase 4, penanda item): label seksi tema HUD diawali `◈` (Primer, spesifikasi bagian E); tema ORBIT tak berubah.
            if (ornament.kind == DepthOrnamentKind.HUD && rememberItemMarkerSupported()) {
                Text("◈", fontSize = 12.sp, color = ornament.ring.copy(alpha = ornament.ringAlpha), maxLines = 1, softWrap = false)
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text.uppercase(),
                fontSize = 12.sp,
                color = accentColor,
                letterSpacing = 1.4.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.width(8.dp))
            SectionFlourish(ornament, Modifier.weight(1f).height(12.dp))
        }
    }
}

/** Power button — satu-satunya elemen "physical utility" bundar di app (guide poin
 *  3), jadi satu-satunya yang dapat bevel gradient penuh + micro-interaction klik
 *  fisik (guide poin 2: scale + shadow elevation animateDpAsState, PERSIS snippet
 *  guide, bukan lagi custom Paint shadow-layer/inner-shadow-well neumorphic). Saat
 *  `pressed` (state ON/aktif), elevation dijatuhkan ke 0 dan ring accent primary
 *  menyala — kesan "ditekan masuk", tanpa reimplementasi inner-shadow terpisah. */
@Composable
internal fun SkeuPowerButton(
    pressed: Boolean,
    ringColor: Color?,
    onClick: () -> Unit,
    contentDescription: String,
    content: @Composable BoxScope.() -> Unit
) {
    val desc = contentDescription
    val tokens = LocalSkeuTokens.current
    // Batch 218: knob daya Neumorphism = bentuk leaf (DepthStyle.knobShape, B219: generik per tema); tema tanpa knobShape tetap lingkaran.
    val shape: Shape = tokens.depth?.knobShape ?: CircleShape

    val interactionSource = remember { MutableInteractionSource() }
    val isPressedState = interactionSource.collectIsPressedAsState()
    val isPressedNow by isPressedState
    val scale by animateFloatAsState(if (isPressedNow) 0.97f else 1f, label = "powerBtnScale")
    val elevation by animateDpAsState(if (pressed || isPressedNow) 0.dp else 6.dp, label = "powerBtnElevation")
    // Batch 180: depth != null (Old Money) = timbul saat diam, CEKUNG saat ON/ditekan (sumur).
    // Batch 383 (Fase 5 relief): tema berkedalaman = elemen dorong relief (`reliefPush`); ON = `held` cekung, ditekan = cekung sesaat.
    val depth = tokens.depth

    Box(
        modifier = Modifier
            .size(64.dp)
            // Batch 355 (audit anti-jank): `scale` = State animasi; dibaca di fase GAMBAR (graphicsLayer), bukan komposisi, agar tombol tak direkomposisi tiap frame animasi.
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            // Batch 52: clip HANYA saat invert/pressed — shadow raised (default)
            // butuh bleed KELUAR lingkaran (kesan extruded, sama seperti
            // SkeuCard), shadow invert/pressed justru harus KEPOTONG di dalam
            // lingkaran biar kebaca cekung (bukan cuma halo warna kebalik).
            .then(if (depth == null && (pressed || isPressedNow)) Modifier.clip(shape) else Modifier)
    ) {
        // Batch 52: dual-shadow KHUSUS Neumorphism (0 efek 3 varian lain — tokens
        // Transparent, `SkeuDualDirectionalShadow` no-op). Raised default, INVERT
        // (cekung) saat `pressed`/ditekan — cue "ditekan masuk" sekarang beneran
        // dari shadow terbalik, bukan cuma elevation->0dp+ring seperti sebelumnya.
        if (depth == null) {
            SkeuDualDirectionalShadow(tokens, shape, depth = 10.dp, invert = pressed || isPressedNow, steps = 5)
        }
        // Batch 376 (anti-jank, beban GPU): `Modifier.shadow` di Compose 1.7 = `graphicsLayer { shadowElevation/shape/clip }` dengan warna
        // bayangan bawaan yang sama, jadi bentuk bayangan IDENTIK. Bedanya `elevation` (State animasi) kini dibaca di fase GAMBAR,
        // bukan komposisi: menekan tombol tak lagi merekomposisi subtree tombol (dan menyusun ulang layer bayangannya) tiap frame animasi.
        val powerShadowShape: Shape = shape
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(if (pressed) Modifier.skeuGlow(tokens.primaryGlow, spread = 14.dp) else Modifier)
                .then(
                    // `depth` = tetap per tema: tema berkedalaman tak punya bayangan elevasi (tanpa layer tambahan, persis perilaku lama).
                    if (depth == null) {
                        Modifier.graphicsLayer {
                            shadowElevation = elevation.toPx()
                            this.shape = powerShadowShape
                            clip = false
                        }
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (depth == null) {
                        Modifier
                            .clip(shape)
                            .background(tokens.bevelBrush)
                            .background(tokens.specularBrush)
                            .border(1.5.dp, tokens.bevelBorderBrush, shape)
                    } else {
                        // Batch 389: butiran dipanggang di dalam isi reliefPush (ikut bergeser saat ditekan); orbit ornamen tetap di atasnya.
                        Modifier
                            .reliefPush(LocalReliefTokens.current, shape, isPressedState, held = pressed)
                            .clip(shape)
                            .depthPlateSurface(depth, depth.keyCorner, DepthPartsGrain)
                            // Batch 405: motif ukiran knob per tema, di dalam isi reliefPush (ikut bergeser saat ditekan), di belakang ikon.
                            .depthKnobMotif(depth, shape, compact = false)
                            .obsidianArt(R.drawable.obs_art_knob, Alignment.Center)
                    }
                )
                .then(
                    if (ringColor != null) Modifier.border(2.dp, ringColor, shape) else Modifier
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClickLabel = desc,
                    role = Role.Button,
                    onClick = onClick
                )
                .semantics { this.contentDescription = desc },
            contentAlignment = Alignment.Center,
            content = content
        )
        // Batch 349: orbit tipis di dalam knob (hanya tema berornamen); tanpa pointer input, klik tetap lewat ke tombol.
        val knobOrnament = depth?.ornament
        if (knobOrnament != null) {
            Box(Modifier.matchParentSize().depthKnobOrbit(knobOrnament))
        }
    }
}

/** Batch 189: fraksi posisi slider 0..1 — dipanggil di fase GAMBAR (jalur depth) atau komposisi (legacy). */
@OptIn(ExperimentalMaterial3Api::class)
private fun sliderFraction(state: SliderState): Float {
    val range = state.valueRange.endInclusive - state.valueRange.start
    return if (range != 0f) ((state.value - state.valueRange.start) / range).coerceIn(0f, 1f) else 0f
}

/** Batch 296: fraksi 0..1 dari titik asal isian [origin] (satuan nilai slider, mis. 0 mB pada slider band Equalizer);
 *  `null` = 0f (isian dari tepi kiri, perilaku lama semua slider). */
@OptIn(ExperimentalMaterial3Api::class)
private fun fillOriginFraction(state: SliderState, origin: Float?): Float {
    if (origin == null) return 0f
    val range = state.valueRange.endInclusive - state.valueRange.start
    return if (range != 0f) ((origin - state.valueRange.start) / range).coerceIn(0f, 1f) else 0f
}

/** Batch 373: ukuran bibir sumur trek (atas 2 dp, bawah 1,5 dp, sama dengan `reliefRecessed`), bayangan dalam trek (2 dp) dan pita bayangan isian. */
private const val RELIEF_TRACK_INSET_DP = 2
private const val RELIEF_TRACK_LIP_TOP_DP = 2f
private const val RELIEF_TRACK_LIP_BOTTOM_DP = 1.5f
private const val RELIEF_TRACK_SHADE_DP = 2f

/** Track slider flat/minimal buat 3 varian (guide poin 3), TAPI Batch 52: track
 *  yang belum terisi (`bgColor`) sekarang dapat inset shadow cekung KHUSUS
 *  Neumorphism (`SkeuDualDirectionalShadow(invert=true)`, 0 efek 3 varian lain)
 *  — cue "tertekan" (guide neumorphism "well/groove" tempat thumb bergerak),
 *  bagian terisi (`trackColor`) TETAP flat solid di atasnya (area itu kebaca
 *  "terisi", bukan cekung). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SkeuSliderTrack(
    sliderState: SliderState,
    activeColor: Color,
    inactiveColor: Color,
    enabled: Boolean,
    // Batch 296: titik asal isian (satuan nilai slider). `null` (bawaan) = isian dari tepi kiri SEPERTI SEBELUMNYA.
    // Non-null = isian dari titik itu ke thumb (B297: tanpa garis penanda), untuk nilai plus-minus (band EQ, 0 mB).
    fillOrigin: Float? = null
) {
    val tokens = LocalSkeuTokens.current
    val trackColor = if (enabled) activeColor else activeColor.copy(alpha = 0.35f)
    val bgColor = if (enabled) inactiveColor else inactiveColor.copy(alpha = 0.5f)
    // Batch 225: trek mengikuti `DepthStyle.trackShape` tiap tema (null = bulat 5dp, Midnight Glass & tema non-depth).
    val shape: Shape = if (tokens.isObsidian) ObsidianHexShape else tokens.depth?.trackShape ?: RoundedCornerShape(5.dp)
    val lava = when {
        !enabled -> null
        tokens.isObsidian -> ObsidianLava
        tokens.isAurora -> AuroraSpectrumBrush
        tokens.isPine -> PineSapBrush
        else -> null
    }
    // Batch 180: depth != null = alur CEKUNG fisik (lantai gelap + bibir luar + bayangan dalam di
    // ATAS bagian terisi, jadi isian pun terlihat tenggelam di alur).
    val depth = tokens.depth
    val hifi = LocalAppThemeStyle.current == AppThemeStyle.STUDIO_EQ
    if (depth != null) {
        // Batch 373 (Fase 4 relief): trek = SUMUR cekung mesin relief (`reliefRecessed`, bayangan dalam 2 dp agar trek 14 dp tidak tertelan),
        // isian = lantai berwarna aksen fitur (`activeColor`; aksen per-fitur TETAP independen dari tema) yang digambar DI ATAS sumur di dalam
        // bibirnya, dengan pita bayangan dalam 2 dp di sisi atas agar isian tetap tampak tenggelam. Nilai dibaca di fase GAMBAR (B189): 0
        // rekomposisi trek per tick drag. Tanpa blur/gradien.
        val relief = LocalReliefTokens.current
        val fillWall = remember(trackColor) { lerp(trackColor, Color.Black, 0.45f) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                // B226: trek 10 -> 14dp supaya siluet khas tema (pojok besar-kecil) terbaca; thumb 22dp tetap lebih tinggi.
                .height(14.dp)
                // B531: Hi-Fi 78, penanda titik nol di atas dan bawah trek (hanya slider plus-minus).
                .then(if (hifi && fillOrigin != null) Modifier.drawBehind {
                    val x = size.width * fillOriginFraction(sliderState, fillOrigin)
                    val gap = 4.dp.toPx()
                    val len = 4.dp.toPx()
                    val stroke = 2.dp.toPx()
                    drawLine(HifiTick, Offset(x, -gap - len), Offset(x, -gap), stroke)
                    drawLine(HifiTick, Offset(x, size.height + gap), Offset(x, size.height + gap + len), stroke)
                } else Modifier)
                .reliefRecessed(relief, shape, insetDp = RELIEF_TRACK_INSET_DP)
                .depthGrainOn(depth, shape)
                // Jalur isian dipanggang SEKALI selebar trek; tiap frame geser hanya memindah `clipRect` (gunting GPU): 0 Path baru, 0 `clipPath`.
                .drawWithCache {
                    val lipTop = RELIEF_TRACK_LIP_TOP_DP.dp.toPx()
                    val fillH = size.height - lipTop - RELIEF_TRACK_LIP_BOTTOM_DP.dp.toPx()
                    val fill = Path()
                    val shade = Path()
                    if (size.width > 0f && fillH > 0f) {
                        fill.addPath(shape.createOutline(Size(size.width, fillH), layoutDirection, this).toDepthPath())
                        val band = Path()
                        band.addRect(Rect(0f, 0f, size.width, min(fillH, RELIEF_TRACK_SHADE_DP.dp.toPx())))
                        shade.op(fill, band, PathOperation.Intersect)
                    }
                    onDrawBehind {
                        // B296: isian dari [asal] ke thumb. `fillOrigin == null` -> x0 = 0 (isian dari tepi kiri).
                        val frac = sliderFraction(sliderState)
                        val origin = fillOriginFraction(sliderState, fillOrigin)
                        val x0 = size.width * min(origin, frac)
                        val x1 = size.width * max(origin, frac)
                        if (x1 > x0 && fillH > 0f) {
                            translate(top = lipTop) {
                                clipRect(left = x0, top = 0f, right = x1, bottom = fillH) {
                                    if (lava != null) {
                                        drawPath(fill, lava)
                                    } else {
                                        drawPath(fill, trackColor)
                                        drawPath(shade, fillWall)
                                    }
                                }
                            }
                        }
                    }
                }
        )
        return
    }
    val fraction = sliderFraction(sliderState)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(shape)
            .background(bgColor)
    ) {
        SkeuDualDirectionalShadow(tokens, shape, depth = 4.5.dp, invert = true, steps = 4)
        if (fillOrigin == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(shape)
                    .background(trackColor)
            )
        } else {
            // B296: isian dari titik asal (jalur tanpa kedalaman): persegi di antara asal dan thumb, terpotong bentuk trek.
            Box(
                modifier = Modifier.fillMaxSize().drawBehind {
                    val origin = fillOriginFraction(sliderState, fillOrigin)
                    val x0 = size.width * min(origin, fraction)
                    val x1 = size.width * max(origin, fraction)
                    if (x1 > x0) drawRect(color = trackColor, topLeft = Offset(x0, 0f), size = Size(x1 - x0, size.height))
                }
            )
        }
    }
}

/** Knob slider — guide §13 "Tactile Slider": radial gradient RESTRAINED
 *  (`GlassHighlight` -> `GlassElevated`, contoh persis guide), accent HANYA sebagai
 *  tint tipis + border ring buat "clear active/inactive distinction" — BUKAN lagi
 *  radial gradient putih->accent ala dial logam (guide §13 eksplisit: "Avoid metallic
 *  realism that conflicts with the glass aesthetic"). */
@Composable
private fun SkeuSliderThumb(accentColor: Color, enabled: Boolean) {
    val tokens = LocalSkeuTokens.current
    val shape: Shape = tokens.depth?.knobShape ?: CircleShape
    val ringAlpha = if (enabled) 1f else 0.4f
    // Batch 373 (Fase 4 relief): thumb = lempeng timbul mesin relief (`reliefRaised`, ekstrusi padat ke kanan-bawah, bibir kiri-atas terang)
    // dengan titik aksen fitur di tengah (isyarat aktif/nonaktif a11y tetap warna + posisi). Bentuk knob tema (`knobShape`) dipertahankan.
    val depth = tokens.depth
    if (LocalAppThemeStyle.current == AppThemeStyle.STUDIO_EQ) {
        HifiSliderThumb(accentColor.copy(alpha = ringAlpha))
        return
    }
    if (depth != null) {
        Box(
            modifier = Modifier
                .size(SkeuSliderThumbSize)
                .reliefRaised(LocalReliefTokens.current, shape)
                .depthGrainOn(depth, shape)
                // Batch 405: motif ringkas di atas lempeng; titik aksen fitur di tengah tetap di paling atas.
                .depthKnobMotif(depth, shape, compact = true),
            contentAlignment = Alignment.Center
        ) {
            if (tokens.hasArt) {
                Box(Modifier.matchParentSize().obsidianArt(R.drawable.obs_art_gem, Alignment.Center))
            } else {
                Box(Modifier.matchParentSize().themeGem(depth.knobDecor?.motif, accentColor.copy(alpha = ringAlpha)))
            }
        }
        return
    }
    val dialBrush = Brush.radialGradient(
        colors = listOf(
            tokens.sliderKnobHighlight,
            lerp(tokens.elevatedSurface, accentColor, if (enabled) 0.30f else 0.08f)
        )
    )
    Box(
        modifier = Modifier
            .size(SkeuSliderThumbSize)
            .shadow(elevation = if (enabled) 4.dp else 0.dp, shape = shape, clip = false)
            .clip(shape)
            .background(dialBrush)
            .border(2.dp, accentColor.copy(alpha = ringAlpha), shape)
    )
}

private val HifiTick = Color(0xFF7586A6)
private val HifiGrip = Color(0xFFC9D3E6)
private val HifiThumbFace = listOf(Color(0xFF7586A6), Color(0xFF3A4864), Color(0xFF222C42))
private val HifiThumbShade = Color(0xFF060A12)

/** Kenop logam Hi-Fi 78: lebar = [SkeuSliderThumbSize] (hit-test tetap), tinggi 29 dp, garis tengah = aksen fitur. */
@Composable
private fun HifiSliderThumb(accent: Color) {
    Box(
        Modifier
            .size(width = SkeuSliderThumbSize, height = 29.dp)
            .drawWithCache {
                val radius = CornerRadius(6.dp.toPx())
                val face = Brush.verticalGradient(HifiThumbFace)
                val rim = Stroke(width = 1.5.dp.toPx())
                val drop = 3.dp.toPx()
                val grip = 2.dp.toPx()
                onDrawBehind {
                    drawRoundRect(HifiThumbShade, topLeft = Offset(0f, drop), cornerRadius = radius)
                    drawRoundRect(face, cornerRadius = radius)
                    drawRoundRect(HifiTick, cornerRadius = radius, style = rim)
                    listOf(0.3f, 0.7f).forEach { at ->
                        val x = size.width * at
                        drawLine(HifiGrip, Offset(x, size.height * 0.28f), Offset(x, size.height * 0.72f), grip, StrokeCap.Round)
                    }
                    drawLine(
                        accent,
                        Offset(size.width / 2f, size.height * 0.26f),
                        Offset(size.width / 2f, size.height * 0.74f),
                        3.dp.toPx(),
                        StrokeCap.Round
                    )
                }
            }
    )
}

/** Batch 172: lebar thumb (dipakai `SkeuSliderThumb` DAN hitung posisi thumb di gate sentuh) dan
 *  radius horizontal "pegang thumb" dari titik tengah thumb. */
private val SkeuSliderThumbSize = 22.dp
private val SliderGrabRadius = 32.dp

/** Batch 436 (request user): ketukan dan geser dari titik mana pun mengubah nilai; aturan "hanya dari thumb" di bawah ini TIDAK berlaku lagi.
 *  Batch 172-174 (request user: slider sentuh-jauh-dari-thumb; B174: "di-tap bukan di-drag malah
 *  ngikut = regresi"). Slider HANYA berubah lewat DRAG yang dimulai dekat thumb
 *  ([SliderGrabRadius], horizontal); TAP (di mana pun) TIDAK pernah mengubah nilai. Semua sentuhan
 *  diproses di sini: `pointerInput` pass `Initial` (jalan SEBELUM handler bawaan `Slider`)
 *  mengonsumsi event down → onPress/onTap Slider M3 (sumber lompatan/`pressOffset` yang membuat
 *  thumb "ngikut" titik tap atau meloncat di awal drag) tak pernah jalan. Setelah gerak melewati
 *  `touchSlop`: dominan horizontal + mulai dekat thumb = drag RELATIF (nilai = nilai saat down +
 *  geseran jari, lewat `snapToStep` B169, tanpa lompatan); dominan horizontal tapi mulai jauh =
 *  diblok (event dikonsumsi); dominan vertikal = scroll → TIDAK dikonsumsi, halaman tetap scroll.
 *  Akhir drag memanggil [onDragEnd] (haptic). Beda dari Batch 138 (di-revert B140): key `Unit`
 *  TANPA `value` (tak ada restart paksa), nilai terkini lewat [State] (`rememberUpdatedState`),
 *  dedupe emisi pakai variabel lokal gesture (bukan `value` yang bisa basi antar-rekomposisi).
 *  Batch 303 (laporan user: "slider digeser lalu jari menjauh dari lintasan langsung terhempas ke 0%"; penyebab
 *  pasti BELUM terbukti): (1) geseran jari dijumlahkan dari perubahan posisi PER EVENT
 *  (`positionChangeIgnoreConsumed`), bukan `posisi - posisi-down` yang ikut berubah bila node bergeser di antara
 *  event; (2) [touching] true selama sentuhan, supaya `onValueChange` internal `Slider` M3 (yang memakai
 *  `rawOffset` miliknya sendiri yang basi karena nilai digerakkan dari luar) diabaikan selagi jari menyentuh;
 *  (3) lonjakan nilai > 50% rentang dalam SATU event dicatat di logcat (tag `SliderDrag`) sebagai bukti.
 *  Batch 304 (B303 belum menyembuhkan; log debug user tak memuat baris `SliderDrag` apa pun): event geser janggal
 *  (bukan angka / melompat > 60% lebar lintasan dalam satu event) DIABAIKAN, dan tiap drag dirangkum 1 baris log
 *  (`drag selesai [label]`: awal, akhir, jumlah emisi, geseran, alasan berhenti, apakah event dikonsumsi induk)
 *  supaya penyebab "terhempas ke 0%" bisa dibuktikan, bukan ditebak. */
private fun Modifier.thumbOnlyDrag(
    // Posisi thumb mentah selagi digeser (mengikuti jari tanpa loncat per langkah); `NaN` = tidak menggeser. Nilai yang diterapkan TETAP ter-snap.
    visual: MutableFloatState,
    enabled: State<Boolean>,
    value: State<Float>,
    range: State<ClosedFloatingPointRange<Float>>,
    step: State<Float>,
    isRtl: State<Boolean>,
    onDrag: State<(Float) -> Unit>,
    onDragEnd: State<() -> Unit>,
    touching: MutableState<Boolean>,
    label: String
): Modifier = pointerInput(Unit) {
    val thumbWidthPx = SkeuSliderThumbSize.toPx()
    val grabRadiusPx = SliderGrabRadius.toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val r = range.value
        val span = r.endInclusive - r.start
        val trackWidthPx = size.width - thumbWidthPx
        if (!enabled.value || span <= 0f || trackWidthPx <= 0f) return@awaitEachGesture
        val sign = if (isRtl.value) -1f else 1f
        val startValue = value.value
        val startFraction = ((startValue - r.start) / span).coerceIn(0f, 1f)
        val thumbX = thumbWidthPx / 2f + startFraction * trackWidthPx
        val thumbCenterX = if (isRtl.value) size.width - thumbX else thumbX
        val nearThumb = abs(down.position.x - thumbCenterX) <= grabRadiusPx
        // Batch 436: slider mengikuti jari. Dekat thumb = drag relatif (tanpa lompatan); jauh = mulai dari titik sentuh.
        val touchX = if (isRtl.value) size.width - down.position.x else down.position.x
        val touchFraction = ((touchX - thumbWidthPx / 2f) / trackWidthPx).coerceIn(0f, 1f)
        val anchorFraction = if (nearThumb) startFraction else touchFraction
        val downTaken = down.isConsumed // sentuhan yang menghentikan gulir bukan ketukan
        down.consume()
        var lastEmitted = startValue
        var decided = false
        var horizontal = false
        var dragging = false
        var totalX = 0f
        var totalY = 0f
        var emissions = 0
        var endReason = "batal"
        var consumedByParent = false
        touching.value = true
        try {
            while (true) {
                val change = awaitPointerEvent(PointerEventPass.Initial)
                    .changes.firstOrNull { it.id == down.id }
                if (change == null || !change.pressed) {
                    endReason = if (change == null) "pointer-hilang" else "lepas"
                    if (dragging) {
                        onDragEnd.value.invoke()
                    } else if (!decided && !downTaken && change != null && !change.isConsumed) {
                        // Batch 436: ketukan = lompat ke titik yang diketuk.
                        val tapped = snapToStep(r.start + touchFraction * span, step.value, r)
                        if (tapped != lastEmitted) {
                            lastEmitted = tapped
                            onDrag.value.invoke(tapped)
                            onDragEnd.value.invoke()
                        }
                    }
                    return@awaitEachGesture
                }
                if (change.isConsumed) consumedByParent = true
                val moved = change.positionChangeIgnoreConsumed()
                if (!moved.x.isFinite() || !moved.y.isFinite() || abs(moved.x) > trackWidthPx * 0.6f) {
                    android.util.Log.w(
                        "SliderDrag",
                        "[$label] event geser janggal diabaikan: geser=(${moved.x},${moved.y}) posisi=${change.position} " +
                            "ukuran=${size.width}x${size.height}"
                    )
                    continue
                }
                totalX += moved.x
                totalY += moved.y
                if (!decided && kotlin.math.hypot(totalX, totalY) >= viewConfiguration.touchSlop) {
                    decided = true
                    horizontal = abs(totalX) > abs(totalY)
                    dragging = horizontal
                }
                if (horizontal) change.consume()
                if (dragging) {
                    val fraction = (anchorFraction + sign * totalX / trackWidthPx).coerceIn(0f, 1f)
                    visual.floatValue = r.start + fraction * span
                    val snapped = snapToStep(r.start + fraction * span, step.value, r)
                    if (snapped != lastEmitted) {
                        if (abs(snapped - lastEmitted) > span * 0.5f) {
                            android.util.Log.w(
                                "SliderDrag",
                                "[$label] lonjakan >50% dalam 1 event: awal=$startValue terakhir=$lastEmitted sekarang=$snapped " +
                                    "geser=($totalX,$totalY) posisi=${change.position} ukuran=${size.width}x${size.height}"
                            )
                        }
                        lastEmitted = snapped
                        emissions++
                        onDrag.value.invoke(snapped)
                    }
                }
            }
        } finally {
            touching.value = false
            visual.floatValue = Float.NaN
            if (dragging) {
                android.util.Log.i(
                    "SliderDrag",
                    "drag selesai [$label]: awal=$startValue akhir=$lastEmitted emisi=$emissions geser=($totalX,$totalY) " +
                        "alasan=$endReason dikonsumsiInduk=$consumedByParent ukuran=${size.width}x${size.height}"
                )
            }
        }
    }
}

/** Batch 169 (request user: slider terlalu licin/susah presisi): bulatkan [raw] ke kelipatan
 *  [step] terdekat (dihitung dari 0, bukan dari awal range → 0 mB EQ tetap kena), dibatasi ke
 *  [range]. `step <= 0` = tanpa snap (perilaku lama). SENGAJA dilakukan di callback, BUKAN
 *  `Slider(steps=)`: nilai preset/custom yang tak pas kelipatan tetap tampil apa adanya (label
 *  = posisi thumb) dan tak ada `pointerInput` baru (lihat gatekeeper Batch 138→140). */
private fun snapToStep(raw: Float, step: Float, range: ClosedFloatingPointRange<Float>): Float {
    if (step <= 0f) return raw
    return ((raw / step).roundToInt() * step).coerceIn(range.start, range.endInclusive)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FeatureControl(
    title: String,
    helpText: String,
    value: Float,
    valueLabel: String,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float = 0f,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    accentColor2: Color = accentColor,
    wrapInCard: Boolean = true,
    // Batch 292: jarak judul -> slider. Bawaan 8dp (TIDAK berubah untuk pemakai lama); slider band Equalizer memakai
    // 0dp supaya tiap label lebih dekat ke slidernya sendiri daripada ke slider band di atasnya.
    sliderTopGap: Dp = 8.dp,
    // Batch 296: titik asal isian slider (satuan nilai). `null` = dari kiri (bawaan, semua slider lain tak berubah).
    fillOrigin: Float? = null
) {
    // Batch 486: di Subzero aksen fitur yang terang diganti nada kalem yang sama dengan ubinnya.
    val flatTone = LocalReliefTokens.current.flat
    @Suppress("NAME_SHADOWING") val accentColor = subzeroFeatureTone(accentColor, flatTone)
    @Suppress("NAME_SHADOWING") val accentColor2 = subzeroFeatureTone(accentColor2, flatTone)
    val haptics = rememberAppHaptics()
    // Batch 172: nilai terkini untuk gate sentuh (dibaca di dalam pointerInput(Unit), tanpa restart).
    val latestEnabled = rememberUpdatedState(enabled)
    val latestValue = rememberUpdatedState(value)
    val latestRange = rememberUpdatedState(valueRange)
    val isRtl = rememberUpdatedState(LocalLayoutDirection.current == LayoutDirection.Rtl)
    // Batch 174: drag dari thumb (relatif, tanpa lompatan) diproses `thumbOnlyDrag`; snap B169 di
    // dalamnya, jadi handler cukup meneruskan nilai & memberi haptic di akhir drag.
    val latestStep = rememberUpdatedState(step)
    val latestOnDrag = rememberUpdatedState(onValueChange)
    // Batch 377 (anti-jank): lambda dibuat sekali per `haptics`, bukan objek baru tiap rekomposisi (tiap tick slider).
    val dragEndHandler: () -> Unit = remember<() -> Unit>(haptics) { { haptics.performHapticFeedback(HapticFeedbackType.LongPress) } }
    val latestOnDragEnd = rememberUpdatedState(dragEndHandler)
    // Batch 303: true selama jari menyentuh slider (diisi `thumbOnlyDrag`); dibaca HANYA di callback, tanpa rekomposisi.
    val touching = remember { mutableStateOf(false) }
    val visual = remember { mutableFloatStateOf(Float.NaN) }
    // Batch 304: bukti untuk "terhempas ke 0%": nilai yang turun ke awal rentang dari > 25% rentang dicatat bersama
    // status sentuh, siapa pun penulisnya (drag, preset, efek lain). Hanya membaca; tanpa mengubah perilaku.
    val lastSeenValue = remember { floatArrayOf(value) }
    val lastBlockedLogAt = remember { longArrayOf(0L) }
    SideEffect {
        val prev = lastSeenValue[0]
        if (value != prev) {
            val rangeSpan = valueRange.endInclusive - valueRange.start
            if (rangeSpan > 0f && value <= valueRange.start && prev - valueRange.start > rangeSpan * 0.25f) {
                android.util.Log.w("SliderDrag", "nilai turun ke awal rentang: [$title] $prev -> $value, menyentuh=${touching.value}")
            }
            lastSeenValue[0] = value
        }
    }
    val innerContent: @Composable ColumnScope.() -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (icon != null) {
                    // Batch 39: radius icon-box dari token per-varian (otonom), bukan
                    // const global `SkeuIconBoxRadius` lagi.
                    SkeuCard(radius = LocalSkeuTokens.current.iconBoxRadius) {
                        Box(
                            modifier = Modifier.size(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Text(title, fontWeight = FontWeight.Bold)
            }
            Text(
                valueLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = accentColor,
                fontWeight = FontWeight.ExtraBold
            )
        }
        if (helpText.isNotBlank()) {
            Text(
                helpText,
                style = MaterialTheme.typography.bodySmall,
                color = LocalSkeuTokens.current.mutedText,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        // Batch 305 (bukti log 11 Nov: M3 `Slider` tetap memproses sentuhan vertikal/diagonal di atasnya dan menulis nilai
        // dari `rawOffset` basi = 0% SETELAH jari lepas, melewati bendera `touching`): semua sentuhan ditangkap lapisan
        // saudara DI ATAS `Slider` (hit-test Compose hanya memberi event ke saudara paling atas), sehingga `draggable`/tap
        // M3 tak pernah menerima event. Scroll halaman tetap jalan (event vertikal tidak dikonsumsi, induk tetap melihatnya).
        Box(modifier = Modifier.fillMaxWidth().padding(top = sliderTopGap)) {
            Slider(
                value = if (visual.floatValue.isNaN()) value else visual.floatValue,
                onValueChange = { raw ->
                    // Batch 303: selagi jari menyentuh, nilai HANYA boleh berubah lewat `thumbOnlyDrag`; callback internal
                    // `Slider` M3 diabaikan (rawOffset M3 basi -> bisa melempar nilai ke 0%). Yang lolos hanya aksi
                    // non-sentuh (aksesibilitas/TalkBack, papan tombol). Haptic akhir drag datang dari `thumbOnlyDrag`.
                    if (touching.value) {
                        val nowMs = SystemClock.elapsedRealtime()
                        if (nowMs - lastBlockedLogAt[0] > 250L) {
                            lastBlockedLogAt[0] = nowMs
                            android.util.Log.w("SliderDrag", "[$title] onValueChange internal M3 diabaikan selagi menyentuh: raw=$raw nilai=$value")
                        }
                    } else {
                        val snapped = snapToStep(raw, step, valueRange)
                        // Dengan snap, lewati callback kalau tetap di kelipatan yang sama (jari bergerak
                        // di dalam 1 notch) → tak ada tulis/apply efek berulang untuk nilai identik.
                        if (step <= 0f || snapped != value) onValueChange(snapped)
                    }
                },
                valueRange = valueRange,
                enabled = enabled,
                thumb = { SkeuSliderThumb(accentColor = accentColor2, enabled = enabled) },
                track = { sliderState ->
                    SkeuSliderTrack(
                        sliderState = sliderState,
                        activeColor = accentColor,
                        inactiveColor = accentColor.copy(alpha = 0.18f),
                        enabled = enabled,
                        fillOrigin = fillOrigin
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    // Layer sendiri: geser hanya merekam ulang slider, bukan seluruh kartu/lembar.
                    .graphicsLayer()
                    .semantics { contentDescription = "$title, $valueLabel" }
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .thumbOnlyDrag(visual, latestEnabled, latestValue, latestRange, latestStep, isRtl, latestOnDrag, latestOnDragEnd, touching, title)
            )
        }
    }

    if (wrapInCard) {
        SkeuCard {
            Column(modifier = Modifier.padding(16.dp), content = innerContent)
        }
    } else {
        Column(content = innerContent)
    }
}

/** Batch 88 (user eksplisit minta "rombak total iOS look" — dikerjakan bertahap per
 *  fase, metode HYBRID: pola struktur iOS ditambahkan TANPA ubah warna/bevel/shadow
 *  tiap tema, "ciri khas utama" masing-masing varian TETAP dari `LocalSkeuTokens`
 *  seperti sebelumnya, 0 token baru ditambah ke `SkeuTokens` — kalau nambah field baru
 *  di sana WAJIB diisi ulang ke SEMUA 4 varian, Theme.kt, risiko lupa 1 varian).
 *  FASE 1: garis pemisah tipis ala grouped-list iOS (Settings.app) — dipakai BoosterScreen
 *  buat gabung beberapa `FeatureControl(wrapInCard = false)` ke DALAM 1 `SkeuCard`
 *  (pola `wrapInCard=false` ITU SENDIRI bukan baru — sudah dipakai `EqualizerSection`
 *  sejak lama buat multi-band, di sini dipakai pertama kali buat baris Bass/Virtualizer/
 *  Loudness). Warna pakai `tokens.mutedText` yang SUDAH ada di ke-4 varian (bukan warna
 *  baru) alpha rendah — sengaja TETAP "quiet" (prinsip restraint Batch 34), supaya
 *  garisnya cuma penanda struktur, BUKAN elemen dekoratif baru yang bisa geser
 *  identitas visual tiap tema. `startIndent` default nge-align ke bawah teks judul row
 *  (lewati lebar icon-box 40dp + spacing Row 10dp = 50dp) — inset divider ala iOS asli,
 *  BUKAN garis full-width gaya list Android Material biasa. */
@Composable
internal fun SkeuGroupDivider(startIndent: Dp = 50.dp) {
    // Batch 180: Old Money = alur UKIR (garis gelap + garis sorot gading 1px tepat di bawahnya),
    // bukan garis alpha tipis datar.
    // Batch 373 (Fase 4 relief): tema berkedalaman = alur ukir mesin relief (`ReliefGroove`: parit 2 dp + bibir bawah 1 dp, padat tanpa blur).
    val depth = LocalSkeuTokens.current.depth
    if (depth != null) {
        ReliefGroove(LocalReliefTokens.current, Modifier.padding(start = startIndent, top = 14.dp, bottom = 14.dp))
        return
    }
    HorizontalDivider(
        modifier = Modifier.padding(start = startIndent, top = 14.dp, bottom = 14.dp),
        thickness = 0.6.dp,
        color = LocalSkeuTokens.current.mutedText.copy(alpha = 0.16f)
    )
}

/** Batch 32: toggle/switch tactile — guide §7 "Toggles / Switches" eksplisit minta
 *  physical indentation (bukan pill Material3 default polos yang dipakai sebelumnya,
 *  0 treatment tactile sama sekali). 3 state wajib guide, semua diimplementasi:
 *  OFF = recessed/muted (track abu netral, thumb GlassElevated datar tanpa glow),
 *  ON = active/illuminated (track blend ke accentColor 35%, thumb solid accentColor
 *  + glow tipis via `skeuGlow` — DUA cue sekaligus, structural [posisi+ukuran thumb]
 *  DAN color, sesuai syarat a11y guide §7 "must not depend solely on structural
 *  changes"), PRESSED = thumb mengecil sesaat (scale 0.88, micro-interaction guide §6,
 *  BUKAN exclusively-scale karena posisi+warna tetap jadi cue utama). `onCheckedChange
 *  = null` -> switch murni dekoratif/non-interaktif (dipakai kalau parent Row lain yang
 *  sudah pegang `toggleable` sendiri, pola yang sama dipakai `Switch` Material3). */
@Composable
internal fun SkeuSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true
) {
    // Batch 387 (Fase 6b): jalur switch lama dihapus; semua 7 tema berkedalaman memakai mesin relief.
    if (LocalSkeuTokens.current === RetroSkeuTokens) {
        HardwareToggleSwitch(checked, onCheckedChange, modifier, enabled)
    } else {
        ReliefSwitch(checked, onCheckedChange, modifier, accentColor, enabled)
    }
}

/** Batch 373 (Fase 4 relief): lintasan = sumur cekung (`reliefRecessed`, bayangan dalam 3 dp), ON = lintasan bertint aksen fitur (alpha 0,55, dibaca
 *  di fase gambar) + thumb bergeser ke kanan; thumb = elemen tekan relief (`reliefPush`: diam timbul 3 dp, ditekan = bergeser dan cekung; menggantikan
 *  skala 0,88). Isyarat aktif tetap dua: warna lintasan + posisi thumb. Tanpa glow/blur/ripple; lintasan TIDAK di-clip supaya ekstrusi thumb utuh. */
@Composable
private fun ReliefSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier,
    accentColor: Color,
    enabled: Boolean
) {
    val tokens = LocalSkeuTokens.current
    val relief = LocalReliefTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.collectIsPressedAsState()
    // Batch 377 (anti-jank): bentuk lintasan = konstanta berkas (bukan objek baru per rekomposisi); `tintAlpha` dibiarkan sebagai State
    // (bukan delegasi) supaya bisa jadi kunci cache gambar di bawah dan tetap dibaca di fase gambar.
    val trackShape: Shape = if (tokens.isObsidian) ObsidianSwitchShape else if (relief.flat) RectangleShape else RELIEF_SWITCH_TRACK_SHAPE
    // Batch 471: thumb bulat (serasi lintasan kapsul) dan lebih terang daripada lintasan supaya terbaca saat OFF.
    val thumbShape: Shape = if (relief.flat) RectangleShape else CircleShape
    val thumbTokens = remember(relief) { relief.copy(raisedBg = lerp(relief.raisedBg, Color.White, 0.30f)) }
    val tintAlpha = animateFloatAsState(if (checked && enabled) 0.55f else 0f, label = "reliefSwitchTint")
    val thumbOffset by animateDpAsState(if (checked) RELIEF_SWITCH_TRAVEL else 0.dp, label = "reliefSwitchThumbOffset")
    Box(
        modifier = modifier
            // Batch 435: lintasan tetap tampak 46x26 dp; sakelar yang bisa diketuk memesan tinggi sentuh 48 dp.
            .then(if (onCheckedChange != null) Modifier.minimumInteractiveComponentSize() else Modifier)
            .width(46.dp)
            .height(26.dp)
            .reliefRecessed(relief, trackShape, insetDp = RELIEF_SWITCH_INSET_DP)
            .depthGrainOn(tokens.depth, trackShape)
            // Batch 377: jalur tint dibangun SEKALI per ukuran/bentuk/warna (cache gambar), bukan tiap frame animasi tint.
            .depthDraw("reliefSwitchTint", trackShape, accentColor, tintAlpha) {
                val tintPath = trackShape.createOutline(size, layoutDirection, this).toDepthPath()
                onDrawBehind {
                    val a = tintAlpha.value
                    if (a > 0f) drawPath(tintPath, accentColor.copy(alpha = a))
                }
            }
            .then(
                if (tokens.isObsidian && checked) {
                    Modifier.drawBehind {
                        val y = size.height / 2f
                        drawLine(ObsidianEmber, Offset(9.dp.toPx(), y), Offset(24.dp.toPx(), y), strokeWidth = 2.4.dp.toPx())
                    }
                } else {
                    Modifier
                }
            )
            .then(
                if (onCheckedChange != null) {
                    Modifier.toggleable(
                        value = checked,
                        enabled = enabled,
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Switch,
                        onValueChange = onCheckedChange
                    )
                } else Modifier
            )
            .padding(RELIEF_SWITCH_PAD),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                .size(RELIEF_SWITCH_THUMB)
                .reliefPush(thumbTokens, thumbShape, pressed)
                .alpha(if (enabled) 1f else 0.5f)
                .then(
                    if (tokens.hasArt) {
                        Modifier.obsidianArt(R.drawable.obs_art_gem, Alignment.Center)
                    } else {
                        Modifier.themeGem(tokens.depth?.knobDecor?.motif, if (checked) lerp(accentColor, Color.White, 0.25f) else accentColor.copy(alpha = 0.55f))
                    }
                )
        )
    }
}

// Batch 471: thumb bulat 18 dp + jarak 4 dp; lingkaran beserta ekstrusi 3 dp tetap di dalam lintasan kapsul 46x26 dp.
internal val RELIEF_SWITCH_THUMB = 18.dp
internal val RELIEF_SWITCH_PAD = 4.dp
private val RELIEF_SWITCH_TRACK_SHAPE = RoundedCornerShape(50)
private val RELIEF_SWITCH_TRAVEL = 20.dp
private const val RELIEF_SWITCH_INSET_DP = 3
