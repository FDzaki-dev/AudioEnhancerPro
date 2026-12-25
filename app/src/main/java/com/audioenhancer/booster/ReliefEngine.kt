package com.audioenhancer.booster

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.DrawResult
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas as GfxCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import kotlin.math.ceil

// Batch 366 (Fase 1 dari 5): MODULAR 3D RELIEF ENGINE (spesifikasi user `Modular_3D_Relief_Engine_Spec.txt`,
// edisi dark-mode anti-kamuflase) menggantikan mesin kedalaman bersama lama (`DepthStyle` di Theme.kt +
// `depth*` di SkeuomorphicComponents.kt). Fase 1 = MESIN BARU SAJA, berdiri sendiri di berkas ini, belum
// dipasang ke komponen mana pun (mesin lama tetap jalan sampai fase 5 -> nol regresi). Fase berikut: lihat
// `PROJECT_STATE.md` bagian "Mesin relief".
//
// Prinsip spesifikasi yang dijaga di sini:
//  1) Tangga luminansi 3 tingkat (cekung 4-6 %, kanvas 9-12 %, timbul 14-18 % lightness), selisih >= 4 %.
//  2) Pencahayaan pahat 45 derajat dari kiri-atas, TANPA blur (ekstrusi = salinan bentuk bergeser 1 dp, padat).
//  3) Garis kunci tepi 1-1,5 dp pada ujung ekstrusi (timbul) dan bibir kanan-bawah (cekung).
// Tanpa `BlurMaskFilter`/`RenderEffect`/`Modifier.blur`/bayangan Gaussian (aturan GPU budget proyek; dijaga ReliefEngineTest).

// ---------------------------------------------------------------------------------------------
// Matematika murni (tanpa Compose; diuji di ReliefEngineTest)
// ---------------------------------------------------------------------------------------------

/** Target lightness HSL (0..1) tiap anak tangga. */
internal object ReliefLadder {
    /** Selisih minimum antar-anak tangga (spesifikasi bagian 5). */
    const val MIN_STEP = 0.04f
    const val STEP = 0.05f
    const val CANVAS_MIN = 0.09f
    const val CANVAS_MAX = 0.12f
    const val CANVAS_DEFAULT = 0.105f
    const val RECESSED_MIN = 0.04f
    const val RECESSED_MAX = 0.06f
    const val RAISED_MIN = 0.14f
    const val RAISED_MAX = 0.18f
    const val CAVITY_DEEP = 0.025f
    const val EXTRUDE_WALL = 0.035f
    const val RIM_SEPARATOR = 0.20f

    /** Batch 396 (video HP 19 Des 2026): garis terluar ekstrusi dulu = [RIM_SEPARATOR] (20 %) -> terbaca sebagai garis terang TERPISAH 4 dp dari
     *  permukaan (tampak seperti border bergeser). Kini kanvas + 3 %: tetap pembatas tipis, tak lagi menyaingi permukaan (14-18 %). */
    const val SLAB_EDGE_ABOVE_CANVAS = 0.03f
    const val BEVEL_LIGHT = 0.28f
}

internal class ReliefSteps(val recessed: Float, val canvas: Float, val raised: Float)

/** Tangga 3 tingkat dari lightness kanvas: kanvas dijepit 9-12 %, cekung = kanvas - 5 % (4-6 %), timbul = kanvas + 5 % (14-18 %).
 *  Selisih cekung->kanvas dan kanvas->timbul selalu >= [ReliefLadder.MIN_STEP]. */
internal fun reliefSteps(canvasLightness: Float): ReliefSteps {
    val canvas = canvasLightness.coerceIn(ReliefLadder.CANVAS_MIN, ReliefLadder.CANVAS_MAX)
    val recessed = (canvas - ReliefLadder.STEP).coerceIn(ReliefLadder.RECESSED_MIN, ReliefLadder.RECESSED_MAX)
    val raised = (canvas + ReliefLadder.STEP).coerceIn(ReliefLadder.RAISED_MIN, ReliefLadder.RAISED_MAX)
    return ReliefSteps(recessed, canvas, raised)
}

internal class ReliefHsl(val hue: Float, val saturation: Float, val lightness: Float)

/** RGB (0..1) -> HSL; hue dalam derajat 0..360. */
internal fun reliefRgbToHsl(r: Float, g: Float, b: Float): ReliefHsl {
    val max = maxOf(r, maxOf(g, b))
    val min = minOf(r, minOf(g, b))
    val l = (max + min) / 2f
    val d = max - min
    if (d < 1e-6f) return ReliefHsl(0f, 0f, l)
    val s = d / (1f - kotlin.math.abs(2f * l - 1f))
    var h = when {
        max == r -> (g - b) / d
        max == g -> (b - r) / d + 2f
        else -> (r - g) / d + 4f
    }
    if (h < 0f) h += 6f
    return ReliefHsl(h * 60f, s.coerceIn(0f, 1f), l)
}

/** HSL -> RGB (0..1) sebagai larik (r, g, b). */
internal fun reliefHslToRgb(hue: Float, saturation: Float, lightness: Float): FloatArray {
    val c = (1f - kotlin.math.abs(2f * lightness - 1f)) * saturation
    val hp = (((hue % 360f) + 360f) % 360f) / 60f
    val x = c * (1f - kotlin.math.abs(hp % 2f - 1f))
    val r1: Float
    val g1: Float
    val b1: Float
    when {
        hp < 1f -> { r1 = c; g1 = x; b1 = 0f }
        hp < 2f -> { r1 = x; g1 = c; b1 = 0f }
        hp < 3f -> { r1 = 0f; g1 = c; b1 = x }
        hp < 4f -> { r1 = 0f; g1 = x; b1 = c }
        hp < 5f -> { r1 = x; g1 = 0f; b1 = c }
        else -> { r1 = c; g1 = 0f; b1 = x }
    }
    val m = lightness - c / 2f
    return floatArrayOf(r1 + m, g1 + m, b1 + m)
}

private fun reliefHsl(h: Float, s: Float, l: Float): Color {
    val rgb = reliefHslToRgb(h, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
    return Color(rgb[0].coerceIn(0f, 1f), rgb[1].coerceIn(0f, 1f), rgb[2].coerceIn(0f, 1f))
}

private fun Color.toReliefHsl(): ReliefHsl {
    val argb = toArgb()
    return reliefRgbToHsl(
        ((argb shr 16) and 0xFF) / 255f,
        ((argb shr 8) and 0xFF) / 255f,
        (argb and 0xFF) / 255f
    )
}

/** Radius minimum (dp) agar sebuah pojok dianggap bulat (bukan sudut). */
internal const val RELIEF_ROUND_CORNER_DP = 8

/** Batch 460: true bila minimal satu pojok masih terbaca sebagai sudut (radius < [roundFromPx]). Bentuk yang keempat pojoknya bulat tidak
 *  diberi bingkai bibir saat timbul: bibir persegi yang diklip bentuk bulat terputus di lengkungan dan tampak abnormal. */
internal fun reliefHasCorner(cornerRadiiPx: FloatArray, roundFromPx: Float): Boolean = cornerRadiiPx.any { it < roundFromPx }

// ---------------------------------------------------------------------------------------------
// Token universal (spesifikasi bagian 2) + pemetaan 7 tema
// ---------------------------------------------------------------------------------------------

/** Token kedalaman agnostik-tema. Nama = variabel CSS spesifikasi: `--z-cavity-deep`, `--z-recessed-bg`, `--z-canvas-bg`,
 *  `--z-raised-bg`, `--z-bevel-light`, `--z-rim-separator`, `--z-extrude-wall`, `--theme-accent`, `--theme-accent-wall`,
 *  `--theme-accent-rim`. Tema cukup mengganti hue/saturasi dasar + warna aksen; rumus kedalaman ikut menyesuaikan. */
@Immutable
internal data class ReliefTokens(
    val cavityDeep: Color,
    val recessedBg: Color,
    val canvasBg: Color,
    val raisedBg: Color,
    val bevelLight: Color,
    val rimSeparator: Color,
    val extrudeWall: Color,
    val accent: Color,
    val accentWall: Color,
    val accentRim: Color,
    /** Batch 396: garis terluar ekstrusi lempeng (langkah terjauh); bibir sumur dan `ReliefGroove` tetap memakai [rimSeparator]. */
    val slabEdge: Color = rimSeparator
)

/** Nilai bawaan netral gelap persis spesifikasi bagian 2 (dipakai bila tema belum menyuntikkan token). */
internal val ReliefNeutralDark = ReliefTokens(
    cavityDeep = Color(0xFF050608),
    recessedBg = Color(0xFF0C0E12),
    canvasBg = Color(0xFF14171F),
    raisedBg = Color(0xFF1D222D),
    bevelLight = Color(0xFF3C4454),
    rimSeparator = Color(0xFF2C3340),
    extrudeWall = Color(0xFF080A0E),
    accent = Color(0xFF3B82F6),
    accentWall = Color(0xFF1D4ED8),
    accentRim = Color(0xFF93C5FD),
    slabEdge = Color(0xFF1B2029)
)

/** Bangun token dari hue/saturasi dasar tema + warna aksen. Saturasi dasar dijepit 6-40 % supaya tangga gelap tidak norak. */
internal fun buildReliefTokens(
    baseHue: Float,
    baseSaturation: Float,
    accent: Color,
    canvasLightness: Float = ReliefLadder.CANVAS_DEFAULT
): ReliefTokens {
    val s = baseSaturation.coerceIn(0.06f, 0.40f)
    val steps = reliefSteps(canvasLightness)
    val a = accent.toReliefHsl()
    return ReliefTokens(
        cavityDeep = reliefHsl(baseHue, s, ReliefLadder.CAVITY_DEEP),
        recessedBg = reliefHsl(baseHue, s, steps.recessed),
        canvasBg = reliefHsl(baseHue, s, steps.canvas),
        raisedBg = reliefHsl(baseHue, s, steps.raised),
        bevelLight = reliefHsl(baseHue, s, ReliefLadder.BEVEL_LIGHT),
        rimSeparator = reliefHsl(baseHue, s, ReliefLadder.RIM_SEPARATOR),
        extrudeWall = reliefHsl(baseHue, s, ReliefLadder.EXTRUDE_WALL),
        accent = accent,
        accentWall = reliefHsl(a.hue, a.saturation, (a.lightness * 0.55f).coerceIn(0.08f, 0.40f)),
        accentRim = reliefHsl(a.hue, a.saturation * 0.85f, (a.lightness + 0.25f).coerceIn(0.70f, 0.88f)),
        slabEdge = reliefHsl(baseHue, s, steps.canvas + ReliefLadder.SLAB_EDGE_ABOVE_CANVAS)
    )
}

internal fun reliefTokensFrom(base: Color, accent: Color): ReliefTokens {
    val b = base.toReliefHsl()
    return buildReliefTokens(b.hue, b.saturation, accent)
}

/** Pemetaan 8 tema -> token relief (dasar = warna latar tema, aksen = warna utama tema). Id internal tema TIDAK berubah. */
/** Batch 420: [auroraPhase] (0..3) hanya dibaca tema Aurora Borealis (aksen relief = `active-1` fase aktif); tema lain mengabaikannya. */
internal fun reliefTokensFor(style: AppThemeStyle, auroraPhase: Int = 0): ReliefTokens = when (style) {
    AppThemeStyle.AMOLED_GLASS -> reliefTokensFrom(GlassBase, MidnightBlueAccent)
    AppThemeStyle.RADICAL_SKEUO -> reliefTokensFrom(RadicalSurface, RadicalAccent)
    AppThemeStyle.SKEUOMORPHISM -> reliefTokensFrom(NeumoBackground, NeumoMistyPine)
    AppThemeStyle.STUDIO_EQ -> reliefTokensFrom(StudioEqBackground, StudioEqAccent)
    AppThemeStyle.SERENE_M3 -> reliefTokensFrom(SereneBackground, SereneAccent)
    AppThemeStyle.OLD_MONEY -> reliefTokensFrom(OldMoneyBackground, OldMoneyAccent)
    AppThemeStyle.SPACE -> reliefTokensFrom(SpaceBackground, SpaceAccent)
    AppThemeStyle.AURORA_BOREALIS -> reliefTokensFrom(BorealBackground, borealPhaseAccent(auroraPhase))
    AppThemeStyle.RETRO_HARDWARE -> reliefTokensFrom(RetroChassis, RetroAmber)
}

internal val LocalReliefTokens = compositionLocalOf { ReliefNeutralDark }

@Composable
internal fun rememberReliefTokens(style: AppThemeStyle, auroraPhase: Int = 0): ReliefTokens = remember(style, auroraPhase) { reliefTokensFor(style, auroraPhase) }

// ---------------------------------------------------------------------------------------------
// Primitif gambar (spesifikasi bagian 3-4). Semua padat, 0 blur; bentuk bebas (spesifikasi sengaja tanpa radius).
// ---------------------------------------------------------------------------------------------

/** Anak tangga ekstrusi: tiap langkah = 1 dp (spesifikasi `1px 1px 0` ... `5px 5px 0`). */
internal const val RELIEF_SLAB_STEPS = 5
internal const val RELIEF_ACCENT_SLAB_STEPS = 4
internal const val RELIEF_PUSH_STEPS = 3

private const val PUSH_SHIFT_DP = 3
private const val PUSH_INSET_DP = 3
private const val WELL_INSET_DP = 5

/** `drawWithCache` dgn lambda STABIL (kesamaan = kesamaan kunci) — pola `DepthDrawBlock` B190: rantai modifier yang diulang saat
 *  rekomposisi dgn kunci sama TIDAK meng-invalidate cache gambar. Kunci PERTAMA = [tag] unik per jenis modifier. */
private class ReliefDrawBlock(
    private val keys: List<Any?>,
    private val block: CacheDrawScope.() -> DrawResult
) : (CacheDrawScope) -> DrawResult {
    override fun invoke(scope: CacheDrawScope): DrawResult = scope.block()

    override fun equals(other: Any?): Boolean = other is ReliefDrawBlock && other.keys == keys

    override fun hashCode(): Int = keys.hashCode()
}

private fun Modifier.reliefDraw(tag: String, vararg keys: Any?, block: CacheDrawScope.() -> DrawResult): Modifier =
    this.drawWithCache(ReliefDrawBlock(listOf(tag, *keys), block))

private fun Outline.toReliefPath(): Path {
    val o = this
    return when (o) {
        is Outline.Rectangle -> Path().apply { addRect(o.rect) }
        is Outline.Rounded -> Path().apply { addRoundRect(o.roundRect) }
        is Outline.Generic -> o.path
    }
}

/** Dua poligon bibir: first = atas+kiri (miter diagonal di pojok kanan-atas & kiri-bawah seperti border CSS), second = kanan+bawah.
 *  Digambar di dalam `clipPath(bentuk)` sehingga pojok membulat/potong mengikuti bentuk. */
private fun reliefBorderPaths(w: Float, h: Float, tl: Float, br: Float): Pair<Path, Path> {
    val topLeft = Path().apply {
        moveTo(0f, 0f); lineTo(w, 0f); lineTo(w - br, tl); lineTo(tl, tl); close()
        moveTo(0f, 0f); lineTo(tl, tl); lineTo(tl, h - br); lineTo(0f, h); close()
    }
    val bottomRight = Path().apply {
        moveTo(w, 0f); lineTo(w, h); lineTo(w - br, h - br); lineTo(w - br, tl); close()
        moveTo(0f, h); lineTo(tl, h - br); lineTo(w - br, h - br); lineTo(w, h); close()
    }
    return topLeft to bottomRight
}

/** Lempeng timbul siap gambar: ekstrusi padat + permukaan + bibir. */
private class ReliefSlab(
    val path: Path,
    val tlPath: Path,
    val brPath: Path,
    val fill: Color,
    val tlColor: Color,
    val brColor: Color,
    val wall: Color,
    val rim: Color,
    val steps: Int,
    val stepPx: Float
)

private fun DrawScope.drawSlab(s: ReliefSlab) {
    // Urutan CSS box-shadow: yang TERAKHIR paling belakang. Garis kunci (langkah terjauh) digambar dulu, lalu dinding ke arah permukaan.
    for (i in s.steps downTo 1) {
        val c = if (i == s.steps) s.rim else s.wall
        translate(0f, i * s.stepPx) { drawPath(s.path, c) }
    }
    drawPath(s.path, s.fill)
    clipPath(s.path) {
        drawPath(s.tlPath, s.tlColor)
        drawPath(s.brPath, s.brColor)
    }
}

/** Sumur cekung siap gambar: lantai + bibir + bayangan dalam padat (offset kiri-atas, `inset N N 0`). */
private class ReliefWell(
    val path: Path,
    val tlPath: Path,
    val brPath: Path,
    val floor: Color,
    val shade: Color,
    val tlColor: Color,
    val brColor: Color,
    val left: Float,
    val top: Float,
    val scaleX: Float,
    val scaleY: Float,
    val insetPx: Float
)

private fun DrawScope.drawWell(wl: ReliefWell) {
    drawPath(wl.path, wl.floor)
    clipPath(wl.path) {
        drawPath(wl.tlPath, wl.tlColor)
        drawPath(wl.brPath, wl.brColor)
    }
    // Bayangan dalam = padding-box (bentuk diskalakan masuk selebar bibir), diisi warna bayangan lalu ditimpa lantai yang digeser
    // (insetPx, insetPx): sisa pita di sisi atas-kiri = bayangan 0 blur seperti CSS.
    withTransform({
        translate(wl.left, wl.top)
        scale(wl.scaleX, wl.scaleY, Offset.Zero)
    }) {
        clipPath(wl.path) {
            drawPath(wl.path, wl.shade)
            translate(wl.insetPx / wl.scaleX, wl.insetPx / wl.scaleY) { drawPath(wl.path, wl.floor) }
        }
    }
}

/** Batch 378 (keluhan user: app lag parah saat bernavigasi; log 19 Des 2026 = GPU-bound: gpu p50 43,4 ms, gambar UI thread 0,4 ms): tiap elemen
 *  relief menggambar 5-9 path anti-alias + `clipPath` di TIAP frame (kartu, ubin, trek, switch, tab). Hasil gambar itu statis selama ukuran/token
 *  sama, jadi dipanggang SEKALI ke bitmap perangkat lunak lalu ditempel 1 `drawImage` per frame (pola `DepthBitmapStore`). Piksel identik dgn
 *  jalur path langsung (urutan operasi sama persis). Di atas [RELIEF_MAX_BITMAP_PIXELS] atau ukuran nol -> jalur path langsung (fallback). */
private const val RELIEF_MAX_BITMAP_PIXELS = 1_200_000L
private const val RELIEF_STORE_MAX_ENTRIES = 96
private const val RELIEF_STORE_MAX_BYTES = 40L * 1024L * 1024L
private const val RELIEF_BYTES_PER_PIXEL = 4L
private const val RELIEF_KIND_SLAB = 1
private const val RELIEF_KIND_WELL = 2
private const val RELIEF_KIND_PUSH_REST = 3
private const val RELIEF_KIND_PUSH_DOWN = 4

private data class ReliefBitmapKey(
    val kind: Int,
    val widthPx: Int,
    val heightPx: Int,
    val density: Float,
    val layoutDirection: Any,
    val shape: Shape,
    val tokens: ReliefTokens,
    val accent: Boolean,
    val variant: Int
)

/** Cache GLOBAL bitmap relief (LRU, dibatasi jumlah entri DAN total byte): elemen berukuran/bentuk/token sama berbagi 1 bitmap, dipakai ulang lintas
 *  rekomposisi dan lintas pindah tab. Diakses dari thread UI (blok cache gambar), tetap disinkronkan. */
private object ReliefBitmapStore {
    private val map = LinkedHashMap<ReliefBitmapKey, ImageBitmap>(128, 0.75f, true)

    fun get(key: ReliefBitmapKey, build: () -> ImageBitmap): ImageBitmap = synchronized(map) {
        val hit = map[key]
        if (hit != null) {
            hit
        } else {
            val fresh = build()
            map[key] = fresh
            var total = 0L
            for (image in map.values) total += image.width.toLong() * image.height.toLong() * RELIEF_BYTES_PER_PIXEL
            val iterator = map.entries.iterator()
            while ((map.size > RELIEF_STORE_MAX_ENTRIES || total > RELIEF_STORE_MAX_BYTES) && map.size > 1 && iterator.hasNext()) {
                val eldest = iterator.next()
                total -= eldest.value.width.toLong() * eldest.value.height.toLong() * RELIEF_BYTES_PER_PIXEL
                iterator.remove()
            }
            fresh
        }
    }
}

/** Ambil/buat bitmap relief seukuran ([widthPx] x [heightPx]) px; null bila ukuran tak wajar (pemanggil jatuh ke gambar path langsung). */
private fun bakeRelief(
    kind: Int,
    shape: Shape,
    tokens: ReliefTokens,
    accent: Boolean,
    variant: Int,
    density: Float,
    layoutDirection: Any,
    widthPx: Float,
    heightPx: Float,
    render: (Int, Int) -> ImageBitmap
): ImageBitmap? {
    val bw = ceil(widthPx).toInt()
    val bh = ceil(heightPx).toInt()
    if (bw <= 0 || bh <= 0 || bw.toLong() * bh.toLong() > RELIEF_MAX_BITMAP_PIXELS) return null
    return ReliefBitmapStore.get(ReliefBitmapKey(kind, bw, bh, density, layoutDirection, shape, tokens, accent, variant)) { render(bw, bh) }
}

/** Setara [drawSlab] (urutan operasi identik) ke bitmap: ekstrusi, permukaan, bibir terklip bentuk. */
private fun renderSlabBitmap(s: ReliefSlab, bw: Int, bh: Int): ImageBitmap {
    val bmp = ImageBitmap(bw, bh, ImageBitmapConfig.Argb8888)
    val canvas = GfxCanvas(bmp)
    val paint = Paint().apply { isAntiAlias = true }
    for (i in s.steps downTo 1) {
        paint.color = if (i == s.steps) s.rim else s.wall
        canvas.save()
        canvas.translate(0f, i * s.stepPx)
        canvas.drawPath(s.path, paint)
        canvas.restore()
    }
    paint.color = s.fill
    canvas.drawPath(s.path, paint)
    canvas.save()
    canvas.clipPath(s.path)
    paint.color = s.tlColor
    canvas.drawPath(s.tlPath, paint)
    paint.color = s.brColor
    canvas.drawPath(s.brPath, paint)
    canvas.restore()
    return bmp
}

/** Setara [drawWell] (urutan operasi identik) ke bitmap: lantai, bibir terklip bentuk, bayangan dalam padat. */
private fun renderWellBitmap(wl: ReliefWell, bw: Int, bh: Int): ImageBitmap {
    val bmp = ImageBitmap(bw, bh, ImageBitmapConfig.Argb8888)
    val canvas = GfxCanvas(bmp)
    val paint = Paint().apply { isAntiAlias = true }
    paint.color = wl.floor
    canvas.drawPath(wl.path, paint)
    canvas.save()
    canvas.clipPath(wl.path)
    paint.color = wl.tlColor
    canvas.drawPath(wl.tlPath, paint)
    paint.color = wl.brColor
    canvas.drawPath(wl.brPath, paint)
    canvas.restore()
    canvas.save()
    canvas.translate(wl.left, wl.top)
    canvas.scale(wl.scaleX, wl.scaleY)
    canvas.clipPath(wl.path)
    paint.color = wl.shade
    canvas.drawPath(wl.path, paint)
    canvas.translate(wl.insetPx / wl.scaleX, wl.insetPx / wl.scaleY)
    paint.color = wl.floor
    canvas.drawPath(wl.path, paint)
    canvas.restore()
    return bmp
}

private fun CacheDrawScope.reliefOutline(shape: Shape): Outline =
    shape.createOutline(Size(size.width, size.height), layoutDirection, this)

private fun CacheDrawScope.reliefPath(shape: Shape): Path = reliefOutline(shape).toReliefPath()

/** Persegi dan bentuk bebas (potong/chamfer) selalu bersudut; hanya [Outline.Rounded] yang bisa bebas sudut. */
private fun CacheDrawScope.reliefFramed(outline: Outline): Boolean {
    if (outline !is Outline.Rounded) return true
    val r = outline.roundRect
    val radii = floatArrayOf(r.topLeftCornerRadius.x, r.topRightCornerRadius.x, r.bottomRightCornerRadius.x, r.bottomLeftCornerRadius.x)
    return reliefHasCorner(radii, RELIEF_ROUND_CORNER_DP.dp.toPx())
}

private fun CacheDrawScope.buildSlab(
    outline: Outline,
    fill: Color,
    tlColor: Color,
    brColor: Color,
    wall: Color,
    rim: Color,
    steps: Int
): ReliefSlab {
    val path = outline.toReliefPath()
    val (tlPath, brPath) = if (reliefFramed(outline)) {
        reliefBorderPaths(size.width, size.height, 1.5.dp.toPx(), 2.dp.toPx())
    } else {
        Path() to Path()
    }
    return ReliefSlab(path, tlPath, brPath, fill, tlColor, brColor, wall, rim, steps, 0.75.dp.toPx())
}

private fun CacheDrawScope.buildWell(
    path: Path,
    floor: Color,
    shade: Color,
    tlColor: Color,
    brColor: Color,
    tlDp: Float,
    brDp: Float,
    insetDp: Int
): ReliefWell {
    val tl = tlDp.dp.toPx()
    val br = brDp.dp.toPx()
    val w = size.width
    val h = size.height
    val (tlPath, brPath) = reliefBorderPaths(w, h, tl, br)
    val sx = if (w > 0f) ((w - tl - br) / w).coerceAtLeast(0.01f) else 1f
    val sy = if (h > 0f) ((h - tl - br) / h).coerceAtLeast(0.01f) else 1f
    return ReliefWell(path, tlPath, brPath, floor, shade, tlColor, brColor, tl, tl, sx, sy, insetDp.dp.toPx())
}

/** (1) ELEVATED SLAB (+Z) dan (2) ACCENT SLAB: permukaan timbul + bibir kiri-atas terang + ekstrusi padat 5 lapis (aksen: 4 lapis).
 *  Ekstrusi menggambar 4-5 dp DI LUAR batas kanan-bawah elemen — pemanggil menyediakan ruang (padding) dan tidak memotongnya (`clip`). */
internal fun Modifier.reliefRaised(tokens: ReliefTokens, shape: Shape, accent: Boolean = false): Modifier =
    reliefDraw("raised", tokens, shape, accent) {
        val slab = if (accent) {
            buildSlab(reliefOutline(shape), tokens.accent, tokens.accentRim, tokens.accentWall, tokens.accentWall, tokens.slabEdge, RELIEF_ACCENT_SLAB_STEPS)
        } else {
            buildSlab(reliefOutline(shape), tokens.raisedBg, tokens.bevelLight, tokens.cavityDeep, tokens.extrudeWall, tokens.slabEdge, RELIEF_SLAB_STEPS)
        }
        // Batch 378: dipanggang ke 1 bitmap (+ ruang ekstrusi di kanan-bawah); fallback = gambar path langsung.
        val image = bakeRelief(
            RELIEF_KIND_SLAB, shape, tokens, accent, 0, density, layoutDirection,
            size.width + slab.steps * slab.stepPx + 1f, size.height + slab.steps * slab.stepPx + 1f
        ) { bw, bh -> renderSlabBitmap(slab, bw, bh) }
        if (image != null) onDrawBehind { drawImage(image) } else onDrawBehind { drawSlab(slab) }
    }

/** (3) RECESSED WELL (-Z) dan (4) ACCENT WELL: lantai cekung + bibir kiri-atas gelap + bibir kanan-bawah terang + bayangan dalam padat
 *  ([insetDp], bawaan 5 dp; Batch 373: trek slider dan lintasan switch yang tipis memakai 2-3 dp supaya sumurnya tidak tertelan bayangan dalam). */
internal fun Modifier.reliefRecessed(
    tokens: ReliefTokens,
    shape: Shape,
    accent: Boolean = false,
    insetDp: Int = WELL_INSET_DP
): Modifier =
    reliefDraw("recessed", tokens, shape, accent, insetDp) {
        val well = if (accent) {
            buildWell(reliefPath(shape), tokens.accent, tokens.accentWall, tokens.accentWall, tokens.accentRim, 2.5f, 1.5f, insetDp)
        } else {
            buildWell(reliefPath(shape), tokens.recessedBg, tokens.cavityDeep, tokens.cavityDeep, tokens.rimSeparator, 2f, 1.5f, insetDp)
        }
        // Batch 378: dipanggang ke 1 bitmap seukuran elemen; fallback = gambar path langsung.
        val image = bakeRelief(
            RELIEF_KIND_WELL, shape, tokens, accent, insetDp, density, layoutDirection, size.width, size.height
        ) { bw, bh -> renderWellBitmap(well, bw, bh) }
        if (image != null) onDrawBehind { drawImage(image) } else onDrawBehind { drawWell(well) }
    }

/** (5) TACTILE PUSH ELEMENT (+Z <-> -Z): diam = timbul dgn ekstrusi 3 dp; ditekan = bergeser (3,3) dp lalu cekung dgn bayangan dalam 3 dp
 *  (isi konten ikut bergeser, seperti `transform: translate(3px, 3px)` spesifikasi). [pressed] dibaca di fase GAMBAR (bukan komposisi),
 *  jadi menekan hanya meng-invalidate gambar. Tanpa ripple: umpan balik = bentuk cekung itu sendiri.
 *  Batch 370 (Fase 3): [accent] = isian aksen (tombol utama, pil terpilih); [held] = selalu dalam keadaan tertekan (pil/ubin terpilih). */
internal fun Modifier.reliefPush(
    tokens: ReliefTokens,
    shape: Shape,
    pressed: State<Boolean>,
    accent: Boolean = false,
    held: Boolean = false
): Modifier =
    reliefDraw("push", tokens, shape, pressed, accent, held) {
        val outline = reliefOutline(shape)
        val path = outline.toReliefPath()
        val rest = if (accent) {
            buildSlab(outline, tokens.accent, tokens.accentRim, tokens.accentWall, tokens.accentWall, tokens.slabEdge, RELIEF_PUSH_STEPS)
        } else {
            buildSlab(outline, tokens.raisedBg, tokens.bevelLight, tokens.cavityDeep, tokens.extrudeWall, tokens.slabEdge, RELIEF_PUSH_STEPS)
        }
        val down = if (accent) {
            buildWell(path, tokens.accent, tokens.accentWall, tokens.accentWall, tokens.accentRim, 2.5f, 1.5f, PUSH_INSET_DP)
        } else {
            buildWell(path, tokens.recessedBg, tokens.cavityDeep, tokens.cavityDeep, tokens.rimSeparator, 2f, 1.5f, PUSH_INSET_DP)
        }
        val shift = PUSH_SHIFT_DP.dp.toPx()
        // Batch 378: keadaan diam dipanggang di blok cache; keadaan DITEKAN dipanggang malas saat pertama kali dipakai (hemat render di tab
        // yang belum disentuh). Fallback tiap keadaan = gambar path langsung.
        val widthPx = size.width
        val heightPx = size.height
        val densityPx = density
        val direction: Any = layoutDirection
        val restImage = bakeRelief(
            RELIEF_KIND_PUSH_REST, shape, tokens, accent, 0, densityPx, direction,
            widthPx + rest.steps * rest.stepPx + 1f, heightPx + rest.steps * rest.stepPx + 1f
        ) { bw, bh -> renderSlabBitmap(rest, bw, bh) }
        val downHolder = arrayOfNulls<ImageBitmap>(1)
        val downTried = BooleanArray(1)
        onDrawWithContent {
            if (held || pressed.value) {
                if (!downTried[0]) {
                    downTried[0] = true
                    downHolder[0] = bakeRelief(
                        RELIEF_KIND_PUSH_DOWN, shape, tokens, accent, PUSH_INSET_DP, densityPx, direction, widthPx, heightPx
                    ) { bw, bh -> renderWellBitmap(down, bw, bh) }
                }
                val downImage = downHolder[0]
                translate(0f, shift) {
                    if (downImage != null) drawImage(downImage) else drawWell(down)
                    this@onDrawWithContent.drawContent()
                }
            } else {
                if (restImage != null) drawImage(restImage) else drawSlab(rest)
                drawContent()
            }
        }
    }

/** (6) ENGRAVED GROOVE (-Z): parit 2 dp gelap + bibir bawah 1 dp terang (pemisah bagian, jalur). Tinggi total 3 dp. */
@Composable
internal fun ReliefGroove(tokens: ReliefTokens, modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(3.dp)
            .drawBehind {
                drawRect(tokens.cavityDeep, topLeft = Offset.Zero, size = Size(size.width, 2.dp.toPx()))
                drawRect(tokens.rimSeparator, topLeft = Offset(0f, 2.dp.toPx()), size = Size(size.width, 1.dp.toPx()))
            }
    )
}
