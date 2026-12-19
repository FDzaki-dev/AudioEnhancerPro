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

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as GfxCanvas
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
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
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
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

private const val DepthWellBitmapScale = 0.75f
private const val DepthTemplateScale = 0.5f
private const val DepthSqrt2 = 1.4142135f

// Template 9-slice bayangan pelat (dp): zona sudut tak-meregang Kx/Ky (>= chamfer 8 + offset
// maks + 2.5 sigma terlebar), margin kiri/atas/kanan/bawah, lebar pita tengah Z. Divalidasi simulasi:
// selisih alpha maks 3%, rata-rata 0.2% vs render langsung. Elemen < 2*Kx x 2*Ky → bitmap sendiri.
private const val SliceKx = 44f
private const val SliceKy = 52f
private const val SliceML = 16f
private const val SliceMT = 10f
private const val SliceMR = 34f
private const val SliceMB = 40f
private const val SliceZ = 8f

/** Satu lapis bayangan jatuh. [dx]/[dy] = offset (dp, + = kanan/bawah, menjauhi cahaya kiri-atas),
 *  [blur] = lebar blur (~2 sigma, dp), [alpha] = kepekatan lapis. */
private class DepthShadowLayer(val dx: Float, val dy: Float, val blur: Float, val alpha: Float)

/** Kumpulan lapis + margin bleed seragam (dp) + skala bitmap untuk jalur bitmap-per-ukuran. */
private class DepthShadowSpec(val layers: List<DepthShadowLayer>, val bleedDp: Float, val scale: Float)

// Knob kecil (thumb slider/switch).
private val DepthKnobShadow = DepthShadowSpec(
    listOf(
        DepthShadowLayer(0.6f, 1.0f, 1.4f, 0.85f),
        DepthShadowLayer(1.8f, 3.0f, 4.0f, 0.55f)
    ),
    10f,
    DepthWellBitmapScale
)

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
/** Batch 386: dekorasi kartu di atas ini (piksel) tak dipanggang (jatuh ke gambar langsung, seperti `RELIEF_MAX_BITMAP_PIXELS`). */
private const val DEPTH_DECOR_MAX_PIXELS = 1_200_000L

/** `BlurMaskFilter.radius` → sigma = 0.57735 * radius + 0.5 (konversi Skia). Dibalik di sini
 *  supaya parameter layer = sigma yang diinginkan (px bitmap), minimal radius 0.5 (radius <= 0
 *  melempar IllegalArgumentException). */
private fun depthBlurRadius(sigmaPx: Float): Float = ((sigmaPx - 0.5f) / 0.57735f).coerceAtLeast(0.5f)

private fun Outline.toDepthPath(): Path {
    val o = this
    return when (o) {
        is Outline.Rectangle -> Path().apply { addRect(o.rect) }
        is Outline.Rounded -> Path().apply { addRoundRect(o.roundRect) }
        is Outline.Generic -> o.path
    }
}

/** Kunci cache global. [kind]: 1 template bayangan pelat, 2 bayangan per-ukuran, 3 bayangan dalam
 *  sumur, 4 permukaan pelat ter-bake, 5 dekorasi kartu relief ter-bake (butiran + ornamen + alur ukir). */
private data class DepthStoreKey(
    val kind: Int,
    val w: Int,
    val h: Int,
    val density: Float,
    val shape: Shape?,
    val style: DepthStyle?,
    val extra: Any?
)

/** Cache GLOBAL bitmap efek (LRU, maks 96 entri DAN 32 MB; Batch 386: batas byte karena dekorasi kartu ikut dipanggang): dibagi lintas elemen
 *  berukuran sama & lintas rekomposisi; memori terbatas. Hanya dipakai dari thread UI (blok cache gambar), tetap disinkronkan. */
private object DepthBitmapStore {
    private const val MAX_ENTRIES = 96
    private const val MAX_BYTES = 32L * 1024L * 1024L
    private const val BYTES_PER_PIXEL = 4L
    private val map = LinkedHashMap<Any, ImageBitmap>(128, 0.75f, true)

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

/** Render bayangan jatuh (timbul) ke bitmap perangkat lunak. Bitmap = bentuk + margin
 *  ([mL],[mT],[mR],[mB] dp); bentuk digambar di (mL, mT). Semua panjang dihitung dalam px-bitmap
 *  (`dp * density * scale`), `Density(k)` membuat sudut chamfer/rounded (dalam dp) ikut skala. */
private fun renderDepthCastShadow(
    shape: Shape,
    wPx: Float,
    hPx: Float,
    density: Float,
    style: DepthStyle,
    layers: List<DepthShadowLayer>,
    mL: Float,
    mT: Float,
    mR: Float,
    mB: Float,
    scale: Float
): ImageBitmap {
    val k = density * scale
    val bw = ceil((wPx + (mL + mR) * density) * scale).toInt().coerceAtLeast(2)
    val bh = ceil((hPx + (mT + mB) * density) * scale).toInt().coerceAtLeast(2)
    val bmp = ImageBitmap(bw, bh, ImageBitmapConfig.Argb8888)
    val canvas = GfxCanvas(bmp)
    val base = shape.createOutline(Size(wPx * scale, hPx * scale), LayoutDirection.Ltr, Density(k)).toDepthPath()
    for (layer in layers) {
        val path = Path().apply { addPath(base, Offset(mL * k + layer.dx * k, mT * k + layer.dy * k)) }
        val paint = Paint().apply {
            isAntiAlias = true
            color = style.castShadow.copy(alpha = layer.alpha)
        }
        paint.asFrameworkPaint().maskFilter =
            BlurMaskFilter(depthBlurRadius(layer.blur * 0.5f * k), BlurMaskFilter.Blur.NORMAL)
        canvas.drawPath(path, paint)
    }
    return bmp
}

/** Render bayangan DALAM (cekung): oklusi ambien merata + bayangan gelap dari dinding sisi kiri-atas
 *  + bibir terang tipis di dinding sisi kanan-bawah, dipotong ke bentuk (`DstOut` pada area luar =
 *  tepi tetap mulus). */
private fun renderDepthWellInner(shape: Shape, wPx: Float, hPx: Float, density: Float, style: DepthStyle): ImageBitmap {
    val bw = (wPx * DepthWellBitmapScale).roundToInt().coerceAtLeast(1)
    val bh = (hPx * DepthWellBitmapScale).roundToInt().coerceAtLeast(1)
    val k = density * DepthWellBitmapScale
    val bmp = ImageBitmap(bw, bh, ImageBitmapConfig.Argb8888)
    val canvas = GfxCanvas(bmp)
    val shapePath = shape.createOutline(Size(bw.toFloat(), bh.toFloat()), LayoutDirection.Ltr, Density(k)).toDepthPath()
    val pad = 48f * k
    fun outside(dx: Float, dy: Float): Path = Path().apply {
        fillType = PathFillType.EvenOdd
        addRect(Rect(-pad + dx, -pad + dy, bw + pad + dx, bh + pad + dy))
        addPath(shapePath, Offset(dx, dy))
    }
    val ao = Paint().apply {
        isAntiAlias = true
        color = style.castShadow.copy(alpha = 0.40f)
    }
    ao.asFrameworkPaint().maskFilter = BlurMaskFilter(depthBlurRadius(2.6f * k), BlurMaskFilter.Blur.NORMAL)
    canvas.drawPath(outside(0.4f * k, 0.6f * k), ao)
    val shadow = Paint().apply {
        isAntiAlias = true
        color = style.castShadow.copy(alpha = 0.85f)
    }
    shadow.asFrameworkPaint().maskFilter = BlurMaskFilter(depthBlurRadius(1.6f * k), BlurMaskFilter.Blur.NORMAL)
    canvas.drawPath(outside(2.0f * k, 2.6f * k), shadow)
    val lip = Paint().apply {
        isAntiAlias = true
        color = style.rimLight.copy(alpha = 0.20f)
    }
    lip.asFrameworkPaint().maskFilter = BlurMaskFilter(depthBlurRadius(0.5f * k), BlurMaskFilter.Blur.NORMAL)
    canvas.drawPath(outside(-1.0f * k, -1.2f * k), lip)
    val cut = Paint().apply {
        isAntiAlias = true
        color = Color.Black
        blendMode = BlendMode.DstOut
    }
    canvas.drawPath(outside(0f, 0f), cut)
    return bmp
}

/** Gambar bitmap bayangan per-ukuran (margin seragam [bleedDp] di semua sisi). */
private fun DrawScope.drawShadowBitmap(bmp: ImageBitmap, density: Float, scale: Float, bleedDp: Float) {
    val m = (bleedDp * density).roundToInt()
    drawImage(
        image = bmp,
        dstOffset = IntOffset(-m, -m),
        dstSize = IntSize((bmp.width / scale).roundToInt(), (bmp.height / scale).roundToInt())
    )
}

/** Gambar template bayangan pelat sebagai 8 irisan (9-slice; irisan tengah tertutup permukaan
 *  pelat opak jadi dilewati). Sudut tak meregang, pita tepi meregang sepanjang sumbunya. */
private fun DrawScope.drawShadowSlices(bmp: ImageBitmap, w: Float, h: Float, density: Float, scale: Float) {
    val q = density * scale
    val f = 1f / scale
    val lw = ((SliceML + SliceKx) * q).roundToInt()
    val cw = (SliceZ * q).roundToInt()
    val rw = bmp.width - lw - cw
    val th = ((SliceMT + SliceKy) * q).roundToInt()
    val ch = (SliceZ * q).roundToInt()
    val bth = bmp.height - th - ch
    val xL0 = -SliceML * density
    val xL1 = xL0 + lw * f
    val xR1 = w + SliceMR * density
    val xR0 = xR1 - rw * f
    val yT0 = -SliceMT * density
    val yT1 = yT0 + th * f
    val yB1 = h + SliceMB * density
    val yB0 = yB1 - bth * f
    fun patch(sx: Int, sy: Int, sw: Int, sh: Int, x0: Float, y0: Float, x1: Float, y1: Float) {
        val ix0 = x0.roundToInt()
        val iy0 = y0.roundToInt()
        val ix1 = x1.roundToInt()
        val iy1 = y1.roundToInt()
        if (sw > 0 && sh > 0 && ix1 > ix0 && iy1 > iy0) {
            drawImage(bmp, IntOffset(sx, sy), IntSize(sw, sh), IntOffset(ix0, iy0), IntSize(ix1 - ix0, iy1 - iy0))
        }
    }
    patch(0, 0, lw, th, xL0, yT0, xL1, yT1)
    patch(lw, 0, cw, th, xL1, yT0, xR0, yT1)
    patch(lw + cw, 0, rw, th, xR0, yT0, xR1, yT1)
    patch(0, th, lw, ch, xL0, yT1, xL1, yB0)
    patch(lw + cw, th, rw, ch, xR0, yT1, xR1, yB0)
    patch(0, th + ch, lw, bth, xL0, yB0, xL1, yB1)
    patch(lw, th + ch, cw, bth, xL1, yB0, xR0, yB1)
    patch(lw + cw, th + ch, rw, bth, xR0, yB0, xR1, yB1)
}

/** Bayangan jatuh (digambar DI BELAKANG, boleh keluar batas — jangan di-clip di atasnya).
 *  [slice] = pakai template 9-slice bersama bila ukuran cukup besar (kartu); selain itu bitmap per-ukuran. */
private fun Modifier.depthCastShadow(
    shape: Shape,
    style: DepthStyle,
    spec: DepthShadowSpec,
    slice: Boolean = false
): Modifier = depthDraw("castShadow", shape, style, spec, slice) {
    val w = size.width
    val h = size.height
    val d = density
    if (w < 1f || h < 1f) {
        onDrawBehind { }
    } else if (slice && w >= 2f * SliceKx * d && h >= 2f * SliceKy * d) {
        val tpl = DepthBitmapStore.get(DepthStoreKey(1, 0, 0, d, shape, style, spec)) {
            renderDepthCastShadow(
                shape, (2f * SliceKx + SliceZ) * d, (2f * SliceKy + SliceZ) * d, d, style, spec.layers,
                SliceML, SliceMT, SliceMR, SliceMB, DepthTemplateScale
            )
        }
        onDrawBehind { drawShadowSlices(tpl, w, h, d, DepthTemplateScale) }
    } else {
        val bmp = DepthBitmapStore.get(DepthStoreKey(2, w.roundToInt(), h.roundToInt(), d, shape, style, spec)) {
            renderDepthCastShadow(
                shape, w, h, d, style, spec.layers, spec.bleedDp, spec.bleedDp, spec.bleedDp, spec.bleedDp, spec.scale
            )
        }
        onDrawBehind { drawShadowBitmap(bmp, d, spec.scale, spec.bleedDp) }
    }
}

/** Bayangan dalam sumur cekung — digambar di ATAS lantai sumur, di dalam bentuk (bitmap sudah
 *  dipotong ke bentuk). Taruh SETELAH `.background(lantai)`, SEBELUM konten/thumb. */
private fun Modifier.depthWellInner(shape: Shape, style: DepthStyle): Modifier = depthDraw("wellInner", shape, style) {
    val w = size.width
    val h = size.height
    val d = density
    if (w < 2f || h < 2f) {
        onDrawBehind { }
    } else {
        val wi = w.roundToInt()
        val hi = h.roundToInt()
        val bmp = DepthBitmapStore.get(DepthStoreKey(3, wi, hi, d, shape, style, null)) {
            renderDepthWellInner(shape, wi.toFloat(), hi.toFloat(), d, style)
        }
        onDrawBehind { drawImage(bmp, dstSize = IntSize(wi, hi)) }
    }
}

/** Bibir luar sumur: garis terang tipis di tepi kanan-bawah LUAR sumur (tempat cahaya menangkap
 *  bibir lubang). Dipasang SEBELUM `.clip(shape)` supaya tidak terpotong; lantai sumur menutupi
 *  sisanya sehingga hanya sabit tipis di kanan-bawah yang tampak. */
private fun Modifier.depthWellLip(shape: Shape, style: DepthStyle): Modifier = depthDraw("wellLip", shape, style) {
    val w = size.width
    val h = size.height
    val shift = Offset(0.7.dp.toPx(), 1.0.dp.toPx())
    val base = if (w >= 1f && h >= 1f) shape.createOutline(size, layoutDirection, this).toDepthPath() else null
    val lip = if (base != null) Path().apply { addPath(base, shift) } else null
    onDrawBehind {
        if (lip != null) drawPath(lip, style.rimLight.copy(alpha = 0.22f))
    }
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

/** Batch 348-351: geometri ornamen kartu hasil [buildCardOrnament]. Path, brush gradasi dan gaya goresan dibuat SEKALI di cache gambar
 *  (ulang hanya saat ukuran/densitas pelat berubah); per frame cuma [drawCardOrnament]. */
private class CardOrnament(
    val spec: DepthOrnament,
    val glow: OrnamentGlow,
    val limb: Rect?,
    val limbStart: Float,
    val limbStyle: Stroke,
    val limbGlowStyle: Stroke,
    val streakA: OrnamentStreak?,
    val streakB: OrnamentStreak?,
    val rings: Path,
    val ringStyle: Stroke,
    val satellite: Offset,
    val satelliteRadius: Float,
    val brackets: Path,
    val bracketStyle: Stroke,
    val links: Path,
    val linkStyle: Stroke,
    val dust: Path,
    val stars: Path
)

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

/** Batch 348-351: susun ornamen pelat [w] x [h] px ([d] = px per dp). B351 (keluhan "terlalu rame, seragam, bikin stuttering"): SEDIKIT, BERVARIASI,
 *  MURAH. Dua ujung pelat jadi "pahlawan": pojok atas = kilau radial + 3 cincin + 2 satelit, busur tepi planet + 2 garis kilau dari pojok besar
 *  ([bigCorner] px, 0 = tanpa busur/garis; [bevel] = lebar bevel px), braket emas di 3 pojok kecil; tepi bawah = rasi 4-6 bintang (lebar >= 190dp).
 *  Bagian tengah pelat tinggi HANYA berisi [midCount] aksen langka (satu per ~340dp, 0-6) yang tiap kalinya memilih salah satu dari 3 motif
 *  (orbit sebagian dari tepi, untai rasi vertikal di pita tepi, bintang "nova" + cincin kecil) dengan sisi, ukuran, dan urutan acak deterministik,
 *  ditambah debu bintang jarang (3-22, tanpa rel/zig-zag/kilau tengah). Ukuran, posisi, dan bentuk tiap kartu berbeda (benih dari ukuran pelat).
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
    val rng = OrnamentRng(((w / d).toInt() * 31 + (h / d).toInt()) xor 0x2F6B1A)
    repeat(3) { rng.next() }
    val rings = Path()
    val stars = Path()
    val links = Path()
    val dust = Path()
    // Pojok atas: ukuran, pusat, dan arah satelit bervariasi per kartu.
    val scale = 0.85f + 0.3f * rng.next()
    val cx = w - (8f + 8f * rng.next()) * d
    val cy = (8f + 10f * rng.next()) * d
    val center = Offset(px(cx), py(cy))
    for (radiusDp in floatArrayOf(34f, 56f, 82f)) {
        rings.addOval(Rect(center, radiusDp * scale * d))
    }
    val dirs = floatArrayOf(-0.82f, 0.57f, -0.57f, 0.82f, -0.94f, 0.34f, -0.34f, 0.94f)
    val di = (rng.next() * 4f).toInt().coerceAtMost(3) * 2
    val dj = (di + 2 + (rng.next() * 3f).toInt().coerceAtMost(2) * 2) % 8
    val satellite = Offset(px(cx + dirs[di] * 56f * scale * d), py(cy + dirs[di + 1] * 56f * scale * d))
    stars.addOval(Rect(Offset(px(cx + dirs[dj] * 82f * scale * d), py(cy + dirs[dj + 1] * 82f * scale * d)), 1.7f * d))
    val glow = OrnamentGlow(
        Brush.radialGradient(
            colors = listOf(spec.ring.copy(alpha = spec.ringAlpha * 0.5f), spec.ring.copy(alpha = 0f)),
            center = center,
            radius = 100f * d
        ),
        center,
        100f * d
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
    val brackets = Path()
    val bi = 5f * d
    val ba = 12f * d
    brackets.moveTo(px(w - bi - ba), py(bi))
    brackets.lineTo(px(w - bi), py(bi))
    brackets.lineTo(px(w - bi), py(bi + ba))
    brackets.moveTo(px(bi), py(h - bi - ba))
    brackets.lineTo(px(bi), py(h - bi))
    brackets.lineTo(px(bi + ba), py(h - bi))
    brackets.moveTo(px(w - bi - ba), py(h - bi))
    brackets.lineTo(px(w - bi), py(h - bi))
    brackets.lineTo(px(w - bi), py(h - bi - ba))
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
        val dir = if (left) 1f else -1f
        val edge = if (left) 7f * d else w - 7f * d
        when (motif) {
            0 -> {
                val c = Offset(px(edge), py(y))
                rings.addOval(Rect(c, 26f * sc * d))
                rings.addOval(Rect(c, 42f * sc * d))
                stars.addOval(Rect(Offset(px(edge + dir * 0.8f * 42f * sc * d), py(y - 0.6f * 42f * sc * d)), 1.8f * d))
            }
            1 -> {
                val xs = floatArrayOf(9f, 14f, 8f, 13f)
                val ys = floatArrayOf(-30f, -10f, 10f, 30f)
                for (i in xs.indices) {
                    val x = px(if (left) xs[i] * d else w - xs[i] * d)
                    val yy = py(y + ys[i] * sc * d)
                    if (i == 0) links.moveTo(x, yy) else links.lineTo(x, yy)
                    stars.addOval(Rect(Offset(x, yy), (1.2f + 0.3f * (i % 2)) * d))
                }
                stars.addSparkle(px(if (left) 8f * d else w - 8f * d), py(y + 10f * sc * d), 5f * d, 1f * d)
            }
            else -> {
                val c = Offset(px(if (left) 12f * d else w - 12f * d), py(y))
                stars.addSparkle(c.x, c.y, 7f * sc * d, 1.3f * d)
                rings.addOval(Rect(c, 11f * sc * d))
            }
        }
    }
    // Rasi tepi bawah: 4-6 bintang, jarak dan tinggi acak, kilau di bintang terbesar.
    if (w >= 190f * d) {
        val n = 4 + (rng.next() * 3f).toInt().coerceAtMost(2)
        var xOff = 20f + 8f * rng.next()
        var bestR = 0f
        var bestX = 0f
        var bestY = 0f
        for (i in 0 until n) {
            val x = px(w - xOff * d)
            val y = py(h - (6f + 8f * rng.next()) * d)
            val r = (1.2f + 0.8f * rng.next()) * d
            if (i == 0) links.moveTo(x, y) else links.lineTo(x, y)
            stars.addOval(Rect(Offset(x, y), r))
            if (r > bestR) {
                bestR = r
                bestX = x
                bestY = y
            }
            xOff += 22f + 12f * rng.next()
        }
        stars.addSparkle(bestX, bestY, 6f * d, 1.2f * d)
    }
    // Debu bintang JARANG (tidak lagi sebanding luas penuh): 3-22 titik kecil.
    val dustCount = ((w / d) * (h / d) / 9000f).toInt().coerceIn(3, 22)
    for (i in 0 until dustCount) {
        val x = (0.06f + 0.88f * rng.next()) * w
        val y = (0.05f + 0.90f * rng.next()) * h
        dust.addOval(Rect(Offset(px(x), py(y)), (0.6f + 0.4f * rng.next()) * d))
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
        rings = rings,
        ringStyle = Stroke(width = 1.1f * d),
        satellite = satellite,
        satelliteRadius = 2.2f * d,
        brackets = brackets,
        bracketStyle = Stroke(width = 1f * d),
        links = links,
        linkStyle = Stroke(width = 0.8f * d),
        dust = dust,
        stars = stars
    )
}

/** Batch 348-351: gambar ornamen kartu — 12 titik panggilan gambar TETAP berapa pun tinggi pelat (satu kilau radial, 2 busur, 2 garis kilau,
 *  1 path cincin, 2 lingkaran satelit, braket, garis rasi, debu, bintang); tanpa loop, tanpa animasi, tanpa layer, tanpa blur. Dipanggil dari
 *  `depthPlateSurface` SESUDAH butiran dan SEBELUM alur ukir + bevel, di belakang konten. */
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
    drawPath(o.rings, spec.ring.copy(alpha = spec.ringAlpha), style = o.ringStyle)
    drawCircle(spec.star.copy(alpha = spec.starAlpha * 0.22f), radius = o.satelliteRadius * 2.6f, center = o.satellite)
    drawCircle(spec.star.copy(alpha = spec.starAlpha), radius = o.satelliteRadius, center = o.satellite)
    drawPath(o.brackets, spec.star.copy(alpha = spec.starAlpha * 0.6f), style = o.bracketStyle)
    drawPath(o.links, spec.star.copy(alpha = spec.starAlpha * 0.38f), style = o.linkStyle)
    drawPath(o.dust, spec.star.copy(alpha = spec.starAlpha * 0.4f))
    drawPath(o.stars, spec.star.copy(alpha = spec.starAlpha))
}

/** Batch 349: orbit tipis di dalam knob daya — cincin, 4 titik penanda, satu satelit berhalo; hanya dipakai bila `DepthStyle.ornament` ada.
 *  Geometri dibuat sekali di cache gambar, 4 panggilan gambar, tanpa animasi. */
private fun Modifier.depthKnobOrbit(spec: DepthOrnament): Modifier = drawWithCache {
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

/** Batch 349: garis hias di kanan label seksi (kilau 4 sudut di pangkal + garis jingga memudar); hanya dipakai bila `DepthStyle.ornament` ada.
 *  2 panggilan gambar, tanpa animasi. */
@Composable
private fun SectionFlourish(spec: DepthOrnament, modifier: Modifier = Modifier) {
    Box(
        modifier.drawWithCache {
            val d = density
            val midY = size.height / 2f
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
    )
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
        if (parts.ornament && ornamentSpec != null) {
            val mirror = corners != null && corners == style.tintedCardCorners
            buildCardOrnament(ornamentSpec, w, h, density, mirror, cornerPx?.get(if (mirror) 2 else 0) ?: 0f, b)
        } else {
            null
        }
    val wi = w.roundToInt()
    val hi = h.roundToInt()
    val ops: DrawScope.() -> Unit = {
        if (face != null) drawImage(face, dstSize = IntSize(wi, hi))
        if (parts.grain) drawRect(brush = DepthGrainBrush, alpha = style.grainAlpha)
        if (ornament != null) drawCardOrnament(ornament)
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
    val worthBaking = ornament != null || framePath != null || facets.isNotEmpty() || face != null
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

/** Kubah knob: sorot radial miring ke arah cahaya (kiri-atas), makin gelap ke kanan-bawah, plus
 *  titik kilau (specular) kecil di sisi cahaya — terbaca sebagai mutiara/kubah licin. */
private fun Modifier.depthDome(hi: Color, lo: Color, style: DepthStyle, knob: Shape? = null): Modifier =
    depthDraw("dome", hi, lo, style, knob) {
        val w = size.width
        val h = size.height
        val dome = Brush.radialGradient(
            colors = listOf(hi, lo),
            center = Offset(w / 2f + style.lightX * w * 0.22f, h / 2f + style.lightY * h * 0.22f),
            radius = (max(w, h) * 0.95f).coerceAtLeast(1f)
        )
        val spec = Brush.radialGradient(
            colors = listOf(style.rimLight.copy(alpha = 0.55f), style.rimLight.copy(alpha = 0f)),
            center = Offset(w / 2f + style.lightX * w * 0.24f, h / 2f + style.lightY * h * 0.24f),
            radius = (max(w, h) * 0.26f).coerceAtLeast(1f)
        )
        // Batch 218/219: knob berbentuk khusus tema (leaf/arch/oktagon/dll) = kubah mengikuti outline-nya, bukan lingkaran.
        val leaf = knob?.createOutline(Size(w, h), layoutDirection, this)?.toDepthPath()
        onDrawBehind {
            if (leaf != null) {
                drawPath(leaf, brush = dome)
                drawPath(leaf, brush = spec)
            } else {
                drawCircle(brush = dome)
                drawCircle(brush = spec)
            }
        }
    }

/** Cincin tepi bundar: terang di sisi cahaya, gelap di sisi sebaliknya (gradien linear searah
 *  cahaya = kecerahan ∝ cos sudut, persis fisika tepi silinder). */
private fun Modifier.depthRingRim(style: DepthStyle, width: Dp, knob: Shape? = null): Modifier =
    depthDraw("ringRim", style, width, knob) {
    val w = size.width
    val h = size.height
    val rimW = width.toPx()
    val r = min(w, h) / 2f
    val cx = w / 2f
    val cy = h / 2f
    val rim = Brush.linearGradient(
        0.00f to style.rimLight.copy(alpha = style.rimLightAlpha),
        0.50f to style.rimLight.copy(alpha = 0f),
        0.51f to style.rimShade.copy(alpha = 0f),
        1.00f to style.rimShade.copy(alpha = style.rimShadeAlpha),
        start = Offset(cx + style.lightX * r, cy + style.lightY * r),
        end = Offset(cx - style.lightX * r, cy - style.lightY * r)
    )
    // Batch 218/219: cincin tepi mengikuti outline knob khusus tema; goresan 2x lebar dipotong ke dalam siluet = tepat selebar rimW di dalam.
    val leaf = knob?.createOutline(Size(w, h), layoutDirection, this)?.toDepthPath()
    onDrawBehind {
        if (leaf != null) {
            clipPath(leaf) { drawPath(leaf, brush = rim, style = Stroke(width = rimW * 2f)) }
        } else {
            drawCircle(brush = rim, radius = (r - rimW / 2f).coerceAtLeast(0.5f), style = Stroke(width = rimW))
        }
    }
}

private fun Modifier.depthKnobFace(style: DepthStyle, hi: Color, lo: Color, knob: Shape? = null): Modifier =
    this.depthDome(hi, lo, style, knob).depthRingRim(style, 1.4.dp, knob)

/** Rim pil stadium: sisi atas/bawah = garis lurus (facet datar → warna seragam: terang di atas,
 *  gelap di bawah), ujung kiri/kanan = busur dgn gradien searah cahaya (kecerahan ∝ cos, sama
 *  seperti `depthRingRim` untuk lingkaran). */
private fun Modifier.depthPillRim(style: DepthStyle, width: Dp): Modifier = depthDraw("pillRim", style, width) {
    val w = size.width
    val h = size.height
    val rimW = width.toPx()
    val half = rimW / 2f
    val r = h / 2f
    val litColor = style.rimLight.copy(alpha = style.rimLightAlpha)
    val shadeColor = style.rimShade.copy(alpha = style.rimShadeAlpha)
    fun capBrush(cx: Float, cy: Float): Brush = Brush.linearGradient(
        0.00f to style.rimLight.copy(alpha = style.rimLightAlpha),
        0.50f to style.rimLight.copy(alpha = 0f),
        0.51f to style.rimShade.copy(alpha = 0f),
        1.00f to style.rimShade.copy(alpha = style.rimShadeAlpha),
        start = Offset(cx + style.lightX * r, cy + style.lightY * r),
        end = Offset(cx - style.lightX * r, cy - style.lightY * r)
    )
    val leftBrush = capBrush(r, r)
    val rightBrush = capBrush(w - r, r)
    val arcSize = Size((h - rimW).coerceAtLeast(1f), (h - rimW).coerceAtLeast(1f))
    onDrawBehind {
        if (w > h) {
            drawLine(litColor, Offset(r, half), Offset(w - r, half), strokeWidth = rimW)
            drawLine(shadeColor, Offset(r, h - half), Offset(w - r, h - half), strokeWidth = rimW)
        }
        drawArc(
            brush = leftBrush,
            startAngle = 90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(half, half),
            size = arcSize,
            style = Stroke(width = rimW)
        )
        drawArc(
            brush = rightBrush,
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w - h + half, half),
            size = arcSize,
            style = Stroke(width = rimW)
        )
    }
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
    content: @Composable RowScope.() -> Unit
) {
    val depth = LocalSkeuTokens.current.depth ?: return
    val shape: Shape = when (kind) {
        DepthKeyShape.Chamfer -> depthCornerShape(depth, depth.keyCorner)
        // Batch 225: chip preset mengikuti `DepthStyle.chipShape` tiap tema (null = pil penuh, Midnight Glass).
        DepthKeyShape.Pill -> depth.chipShape ?: RoundedCornerShape(50)
        DepthKeyShape.Circle -> CircleShape
    }
    val relief = LocalReliefTokens.current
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
                .then(if (flat) Modifier else Modifier.reliefPush(relief, shape, pressedState, accent = enamel != null, held = held))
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

/** Tombol sekunder (kunci timbul, label burgundy diterangkan agar terbaca di permukaan pelat). */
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
        contentColor = lerp(MaterialTheme.colorScheme.primary, LocalReliefTokens.current.accentRim, 0.30f),
        minWidth = 58.dp,
        minHeight = 40.dp,
        contentPadding = contentPadding,
        touchPad = PaddingValues(vertical = 4.dp),
        spacing = 0.dp,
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
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        touchPad = PaddingValues(0.dp),
        spacing = 6.dp
    ) {
        if (leadingIcon != null) leadingIcon()
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = textColor, maxLines = 1)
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
private val DepthTabMinHeight = 42.dp

/** Proyeksi kecepatan lepas-jari (detik) utk memilih tab tujuan saat drag dilepas (flick pendek tetap pindah tab). */
private const val DepthTabFlingProjectionSec = 0.12f

/** Satu baris label tab. Dipakai DUA kali dgn tata letak IDENTIK (lapisan warna redup + lapisan warna aktif) agar
 *  reveal ber-clip pas sampai ke piksel. [interactive] = true HANYA utk lapisan redup (semantik Tab utk TalkBack);
 *  lapisan aktif disembunyikan dari semantik supaya tidak terbaca ganda. Sentuhan ditangani bilah, bukan sel. */
@Composable
private fun DepthTabLabelRow(
    labels: List<String>,
    color: Color,
    selectedIndex: Int,
    interactive: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (interactive) Modifier else Modifier.clearAndSetSemantics { })
    ) {
        labels.forEachIndexed { index, label ->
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
                    .padding(horizontal = if (labels.size > 3) 4.dp else 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = if (labels.size > 3) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    maxLines = 1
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
 *  user). Berlaku di SEMUA tema berkedalaman fisik (`depth != null` = keenam tema sejak B187); bentuk pill = sudut
 *  tema (chamfer/membulat). Tap = pilih tab di titik sentuh; geser horizontal = pill ikut jari, lepas -> snap ke tab
 *  terdekat (+ proyeksi kecepatan); geser vertikal diserahkan ke scroll halaman. `depth == null` -> [legacy]
 *  (ScrollableTabRow lama apa adanya). */
@Composable
internal fun SkeuTabBar(
    labels: List<String>,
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
    val trough = depthCornerShape(depth, depth.panelCorner)
    val keyShape = depthCornerShape(depth, depth.keyCorner)
    val count = labels.size.coerceAtLeast(1)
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
    // Batch 383 (Fase 5 relief): palung = sumur relief; pil = lempeng timbul relief (ekstrusi 5 dp kanan-bawah dipotong palung).
    // Kontrak gestur/glide B191-B195 TIDAK berubah, hanya lapisan visual.
    val relief = LocalReliefTokens.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .reliefRecessed(relief, trough)
            .clip(trough)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp)
                .selectableGroup()
                .pointerInput(count) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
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
                                    } else if (!decided) {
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
            // 1) pill timbul (kunci) — meluncur; berada DI BAWAH kedua lapisan label.
            Box(Modifier.matchParentSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(1f / count)
                        .fillMaxHeight()
                        .graphicsLayer { translationX = position.value * size.width }
                        .reliefRaised(relief, keyShape)
                )
            }
            // 2) label redup, digambar HANYA di luar pill.
            DepthTabLabelRow(
                labels = labels,
                color = tokens.mutedText,
                selectedIndex = selectedIndex,
                interactive = true,
                onSelect = { latestOnSelect(it) },
                modifier = Modifier.depthTabReveal(keyShape, count, inside = false) { position.value }
            )
            // 3) label aktif (primary), digambar HANYA di dalam pill.
            DepthTabLabelRow(
                labels = labels,
                color = MaterialTheme.colorScheme.primary,
                selectedIndex = selectedIndex,
                interactive = false,
                onSelect = { },
                modifier = Modifier.depthTabReveal(keyShape, count, inside = true) { position.value }
            )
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
    if (depth == null) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = confirmButton,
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
        confirmButton = confirmButton,
        modifier = Modifier
            .padding(end = 5.dp, bottom = 5.dp)
            .reliefRaised(LocalReliefTokens.current, dialogShape),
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
                    .then(if (selected) Modifier.border(1.5.dp, primary.copy(alpha = 0.75f), shape) else Modifier),
                content = content
            )
        } else {
            SkeuCard(modifier = Modifier.fillMaxSize(), content = content)
        }
    }
}

/** Batch 362: `ModalBottomSheet` bertema (padanan [SkeuAlertDialog]): `depth == null` -> warna wadah bawaan Material; `depth != null` ->
 *  warna kanvas tangga relief (Batch 383 Fase 5; kartu isi = timbul di atasnya). Selalu terbuka penuh sesuai isi (tanpa keadaan setengah). Isi dibungkus kolom ber-padding 22dp
 *  (sama dgn tepi layar utama) dan hanya bisa digulir bila isi lebih tinggi dari layar (fontScale besar / banyak band EQ). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SkeuBottomSheet(
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val depth = LocalSkeuTokens.current.depth
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (depth != null) LocalReliefTokens.current.canvasBg else BottomSheetDefaults.ContainerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, bottom = 24.dp),
            content = content
        )
    }
}

/** Warna kolom isian: `depth != null` → wadah = lantai sumur gelap (cekung secara tonal);
 *  selain itu = default Material persis. */
@Composable
internal fun skeuFieldColors(): TextFieldColors {
    val depth = LocalSkeuTokens.current.depth
    return if (depth == null) {
        OutlinedTextFieldDefaults.colors()
    } else {
        OutlinedTextFieldDefaults.colors(
            focusedContainerColor = depth.wellFloor,
            unfocusedContainerColor = depth.wellFloor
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
    Box(modifier = Modifier.reliefRecessed(LocalReliefTokens.current, shape)) {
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
                        .then(if (plateLayer != null) Modifier.graphicsLayer(plateLayer) else Modifier.clip(shape))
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
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalSkeuTokens.current
    // Batch 112: shape sekarang `tokens.cardShape` (bukan `RoundedCornerShape`
    // bikin sendiri) — sama fix root-cause seperti `SkeuCard` di atas, 0 param
    // override radius di fungsi ini jadi langsung pakai token, tanpa fallback.
    // Batch 217: kartu status memakai pojok KEBALIKAN kartu biasa bila tema menyediakannya (Neumorphism).
    val leaf = tokens.depth?.tintedCardCorners
    val shape = leaf?.shape ?: tokens.cardShape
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
                        Modifier.reliefPush(LocalReliefTokens.current, shape, isPressedState, held = pressed)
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
    val shape: Shape = tokens.depth?.trackShape ?: RoundedCornerShape(5.dp)
    // Batch 180: depth != null = alur CEKUNG fisik (lantai gelap + bibir luar + bayangan dalam di
    // ATAS bagian terisi, jadi isian pun terlihat tenggelam di alur).
    val depth = tokens.depth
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
                .reliefRecessed(relief, shape, insetDp = RELIEF_TRACK_INSET_DP)
                .drawBehind {
                    // B296: isian dari [asal] ke thumb. `fillOrigin == null` -> x0 = 0 (isian dari tepi kiri).
                    val frac = sliderFraction(sliderState)
                    val origin = fillOriginFraction(sliderState, fillOrigin)
                    val x0 = size.width * min(origin, frac)
                    val fillW = size.width * max(origin, frac) - x0
                    val lipTop = RELIEF_TRACK_LIP_TOP_DP.dp.toPx()
                    val lipBottom = RELIEF_TRACK_LIP_BOTTOM_DP.dp.toPx()
                    val fillH = size.height - lipTop - lipBottom
                    if (fillW > 0f && fillH > 0f) {
                        translate(left = x0, top = lipTop) {
                            val fillPath = shape.createOutline(Size(fillW, fillH), layoutDirection, this).toDepthPath()
                            clipPath(fillPath) {
                                drawPath(fillPath, trackColor)
                                drawRect(fillWall, topLeft = Offset.Zero, size = Size(fillW, min(fillH, RELIEF_TRACK_SHADE_DP.dp.toPx())))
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
    if (depth != null) {
        Box(
            modifier = Modifier
                .size(SkeuSliderThumbSize)
                .reliefRaised(LocalReliefTokens.current, shape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(accentColor.copy(alpha = ringAlpha), CircleShape)
            )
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

/** Batch 172: lebar thumb (dipakai `SkeuSliderThumb` DAN hitung posisi thumb di gate sentuh) dan
 *  radius horizontal "pegang thumb" dari titik tengah thumb. */
private val SkeuSliderThumbSize = 22.dp
private val SliderGrabRadius = 32.dp

/** Batch 172-174 (request user: slider sentuh-jauh-dari-thumb; B174: "di-tap bukan di-drag malah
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
                    if (dragging) onDragEnd.value.invoke()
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
                    dragging = horizontal && nearThumb
                }
                if (horizontal) change.consume()
                if (dragging) {
                    val fraction = (startFraction + sign * totalX / trackWidthPx).coerceIn(0f, 1f)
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
                value = value,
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
                    .semantics { contentDescription = "$title, $valueLabel" }
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .thumbOnlyDrag(latestEnabled, latestValue, latestRange, latestStep, isRtl, latestOnDrag, latestOnDragEnd, touching, title)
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
    // Batch 373 (Fase 4 relief): tema berkedalaman (semua 7 tema saat ini) memakai mesin relief; jalur lama ([LegacySkeuSwitch]) tetap
    // sebagai cadangan tema tanpa kedalaman sampai mesin lama dihapus (Fase 6).
    if (LocalSkeuTokens.current.depth != null) {
        ReliefSwitch(checked, onCheckedChange, modifier, accentColor, enabled)
    } else {
        LegacySkeuSwitch(checked, onCheckedChange, modifier, accentColor, enabled)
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
    val trackShape = RELIEF_SWITCH_TRACK_SHAPE
    val thumbShape: Shape = tokens.depth?.knobShape ?: CircleShape
    val tintAlpha = animateFloatAsState(if (checked && enabled) 0.55f else 0f, label = "reliefSwitchTint")
    val thumbOffset by animateDpAsState(if (checked) RELIEF_SWITCH_TRAVEL else 0.dp, label = "reliefSwitchThumbOffset")
    Box(
        modifier = modifier
            .width(46.dp)
            .height(26.dp)
            .reliefRecessed(relief, trackShape, insetDp = RELIEF_SWITCH_INSET_DP)
            // Batch 377: jalur tint dibangun SEKALI per ukuran/bentuk/warna (cache gambar), bukan tiap frame animasi tint.
            .depthDraw("reliefSwitchTint", trackShape, accentColor, tintAlpha) {
                val tintPath = trackShape.createOutline(size, layoutDirection, this).toDepthPath()
                onDrawBehind {
                    val a = tintAlpha.value
                    if (a > 0f) drawPath(tintPath, accentColor.copy(alpha = a))
                }
            }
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
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                .size(RELIEF_SWITCH_THUMB)
                .reliefPush(relief, thumbShape, pressed)
                .alpha(if (enabled) 1f else 0.5f)
        )
    }
}

private val RELIEF_SWITCH_THUMB = 16.dp
private val RELIEF_SWITCH_TRACK_SHAPE = RoundedCornerShape(50)
private val RELIEF_SWITCH_TRAVEL = 23.dp
private const val RELIEF_SWITCH_INSET_DP = 3

@Composable
private fun LegacySkeuSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier,
    accentColor: Color,
    enabled: Boolean
) {
    val tokens = LocalSkeuTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressedNow by interactionSource.collectIsPressedAsState()
    val trackShape = RoundedCornerShape(50)
    // Batch 180: depth != null = groove CEKUNG (lantai gelap, bukan surfaceVariant yang lebih
    // terang dari pelat); depth == null = nilai lama (`surfaceVariant`) persis.
    val depth = tokens.depth
    val offTrack = depth?.wellFloor ?: MaterialTheme.colorScheme.surfaceVariant

    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> offTrack.copy(alpha = 0.4f)
            checked -> lerp(offTrack, accentColor, 0.55f)
            else -> offTrack
        },
        label = "skeuSwitchTrack"
    )
    val thumbOffset by animateDpAsState(if (checked) 20.dp else 0.dp, label = "skeuSwitchThumbOffset")
    val thumbScale by animateFloatAsState(if (isPressedNow) 0.88f else 1f, label = "skeuSwitchThumbScale")
    val thumbElevation by animateDpAsState(
        targetValue = when {
            !enabled -> 0.dp
            isPressedNow -> 0.5.dp
            checked -> 3.dp
            else -> 1.dp
        },
        label = "skeuSwitchThumbElevation"
    )

    Box(
        modifier = modifier
            .width(46.dp)
            .height(26.dp)
            .then(if (depth != null) Modifier.depthWellLip(trackShape, depth) else Modifier)
            .clip(trackShape)
            // Batch 355: warna lintasan beranimasi dibaca di fase gambar (drawBehind), bukan `background(State)` di komposisi.
            .drawBehind { drawRect(trackColor) }
            .then(
                if (depth == null) {
                    Modifier.border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = if (checked) 0.6f else 0.35f), trackShape)
                } else {
                    Modifier
                }
            )
            .then(if (checked && enabled) Modifier.skeuGlow(accentColor.copy(alpha = 0.3f), spread = 6.dp) else Modifier)
            .then(if (depth != null) Modifier.depthWellInner(trackShape, depth) else Modifier)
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
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        // Batch 52: inset shadow cekung KHUSUS Neumorphism (0 efek 3 varian
        // lain) — groove tempat thumb "duduk", cue "tertekan" (pelengkap raised
        // thumb di bawah).
        if (depth == null) {
            SkeuDualDirectionalShadow(tokens, trackShape, depth = 3.5.dp, invert = true, steps = 4)
        }
        // Batch 218: thumb switch ikut bentuk knob leaf Neumorphism (null = lingkaran).
        val thumbShape: Shape = depth?.knobShape ?: CircleShape
        Box(
            modifier = Modifier
                // Batch 287: overload lambda (dibaca di fase layout) — `thumbOffset` adalah nilai
                // animasi (State), jadi overload non-lambda merekomposisi tiap frame (lint
                // UseOfNonLambdaOffsetOverload, Compose 1.7). Posisi akhir identik.
                .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                .size(20.dp)
                // Batch 355: skala thumb dibaca di fase gambar (lihat tombol daya).
                .graphicsLayer {
                    scaleX = thumbScale
                    scaleY = thumbScale
                }
                .then(
                    if (depth != null) {
                        Modifier.depthCastShadow(thumbShape, depth, DepthKnobShadow)
                    } else {
                        // Batch 376: ekuivalen `Modifier.shadow` (lihat tombol daya), elevasi animasi dibaca di fase gambar.
                        Modifier.graphicsLayer {
                            shadowElevation = thumbElevation.toPx()
                            shape = CircleShape
                            clip = false
                        }
                    }
                )
                .clip(thumbShape)
                .then(
                    if (depth != null) {
                        val hi = if (checked) lerp(accentColor, depth.rimLight, 0.45f) else depth.rimLight
                        val lo = if (checked) lerp(accentColor, Color.Black, 0.30f) else depth.knobShade
                        Modifier.depthKnobFace(depth, hi, lo, depth.knobShape)
                    } else {
                        Modifier.background(if (checked) accentColor else lerp(tokens.elevatedSurface, Color.White, 0.45f))
                    }
                )
                .alpha(if (enabled) 1f else 0.5f)
        )
    }
}
