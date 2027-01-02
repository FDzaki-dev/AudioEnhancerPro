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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as GfxCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import kotlin.math.ceil

// Batch 366 (Fase 1 dari 5): MODULAR 3D RELIEF ENGINE (spesifikasi user lama (`docs/archive/`),
// edisi dark-mode anti-kamuflase) menggantikan mesin kedalaman bersama lama (`DepthStyle` di Theme.kt +
// `depth*` di SkeuomorphicComponents.kt). Fase 1 = MESIN BARU SAJA, berdiri sendiri di berkas ini, belum
// dipasang ke komponen mana pun (mesin lama tetap jalan sampai fase 5 -> nol regresi). Fase berikut: lihat
// `PROJECT_STATE.md` bagian "Mesin relief".
//
// Batch 461: diadaptasi ke `Core_3D_Relief_Engine_Pure.md` (menggantikan spesifikasi lama). Prinsip:
//  1) Fisika sumbu Z saja; warna datang dari token pemanggil, bentuk diwarisi dari pemanggil.
//  2) Kontrak luminansi 8 token terhadap kanvas (timbul, cekung, rim terang/gelap, 3 dinding ekstrusi).
//  3) Cahaya tegak lurus dari atas (X = 0), tanpa blur: ekstrusi = salinan bentuk turun (0, i) dp, ujung bawah dikunci rim terang.
// Tanpa `BlurMaskFilter`/`RenderEffect`/`Modifier.blur`/bayangan Gaussian (aturan GPU budget proyek; dijaga ReliefEngineTest).

// ---------------------------------------------------------------------------------------------
// Matematika murni (tanpa Compose; diuji di ReliefEngineTest)
// ---------------------------------------------------------------------------------------------

/** Selisih lightness HSL (0..1) tiap token terhadap kanvas (rim/permukaan) atau terhadap permukaan timbul (ekstrusi). */
internal object ReliefLadder {
    const val CANVAS_MIN = 0.09f
    const val CANVAS_MAX = 0.12f
    const val CANVAS_DEFAULT = 0.105f
    const val ELEVATED_ABOVE_CANVAS = 0.07f
    const val RECESSED_BELOW_CANVAS = 0.06f
    const val RIM_LIGHT_ABOVE_CANVAS = 0.20f
    const val RIM_DARK_BELOW_CANVAS = 0.10f
    const val EXTRUDE_1_BELOW_ELEVATED = 0.02f
    const val EXTRUDE_2_BELOW_ELEVATED = 0.05f
    const val EXTRUDE_3_BELOW_ELEVATED = 0.08f
}

internal class ReliefSteps(val recessed: Float, val canvas: Float, val raised: Float)

/** Tangga 3 tingkat dari lightness kanvas (dijepit 9-12 %). */
internal fun reliefSteps(canvasLightness: Float): ReliefSteps {
    val canvas = canvasLightness.coerceIn(ReliefLadder.CANVAS_MIN, ReliefLadder.CANVAS_MAX)
    return ReliefSteps(canvas - ReliefLadder.RECESSED_BELOW_CANVAS, canvas, canvas + ReliefLadder.ELEVATED_ABOVE_CANVAS)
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

/** Token kedalaman agnostik-tema. Padanan variabel spesifikasi: `--z-surface-recessed`, `--z-canvas-bg`, `--z-surface-elevated`,
 *  `--z-rim-light`, `--z-rim-dark`, `--z-extrude-1..3`; aksen = warna pemanggil untuk elemen aksen. */
@Immutable
internal data class ReliefTokens(
    val recessedBg: Color,
    val canvasBg: Color,
    val raisedBg: Color,
    val rimLight: Color,
    val rimDark: Color,
    val extrude1: Color,
    val extrude2: Color,
    val extrude3: Color,
    val accent: Color,
    val accentWall: Color,
    val accentRim: Color,
    /** Batch 478: true = lempeng DATAR tanpa gradasi/kilap (Subzero Cartography) + tekstur batimetri di rongga besar. */
    val flat: Boolean = false
)

/** Synthwave Noir: hex persis dari spesifikasi (bukan turunan tangga luminans). */
private val ReliefSynthwave = ReliefTokens(
    recessedBg = SynthWell,
    canvasBg = SynthCanvas,
    raisedBg = SynthRaised,
    rimLight = SynthRimLight,
    rimDark = SynthRimDark,
    extrude1 = SynthExtrude1,
    extrude2 = SynthExtrude2,
    extrude3 = SynthExtrude3,
    accent = SynthAccent,
    accentWall = SynthAccentLo,
    accentRim = SynthAccentHi
)

/** Subzero Cartography: hex persis dari spesifikasi; aksen blok = Boreal Teal, dinding = Deep Fjord, kunci = Glacial Ice. */
/** Batch 527: Hi-Fi 78 bertema terang. `buildReliefTokens` hanya menghasilkan tangga gelap, jadi tokennya eksplisit. */
private val ReliefHifi = ReliefTokens(
    recessedBg = Color(0xFFBAB8B1),
    canvasBg = StudioEqBackground,
    raisedBg = Color(0xFFDAD8D2),
    rimLight = Color(0xFFFFFFFF),
    rimDark = Color(0xFF8B8982),
    extrude1 = Color(0xFFAAA8A1),
    extrude2 = Color(0xFF93918A),
    extrude3 = Color(0xFF7B7972),
    accent = StudioEqAccent,
    accentWall = Color(0xFF5C2203),
    accentRim = Color(0xFFF0A36C)
)

private val ReliefSubzero = ReliefTokens(
    recessedBg = SubzeroWell,
    canvasBg = SubzeroCanvas,
    raisedBg = SubzeroRaised,
    rimLight = SubzeroRimLight,
    rimDark = SubzeroRimDark,
    extrude1 = SubzeroExtrude1,
    extrude2 = SubzeroExtrude2,
    extrude3 = SubzeroExtrude3,
    accent = SubzeroAccent,
    accentWall = SubzeroAccentLo,
    accentRim = SubzeroAccentHi,
    flat = true
)

/** Bawaan netral gelap (dipakai bila tema belum menyuntikkan token). */
internal val ReliefNeutralDark = buildReliefTokens(223f, 0.20f, Color(0xFF3B82F6))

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
        recessedBg = reliefHsl(baseHue, s, steps.recessed),
        canvasBg = reliefHsl(baseHue, s, steps.canvas),
        raisedBg = reliefHsl(baseHue, s, steps.raised),
        rimLight = reliefHsl(baseHue, s, steps.canvas + ReliefLadder.RIM_LIGHT_ABOVE_CANVAS),
        rimDark = reliefHsl(baseHue, s, steps.canvas - ReliefLadder.RIM_DARK_BELOW_CANVAS),
        extrude1 = reliefHsl(baseHue, s, steps.raised - ReliefLadder.EXTRUDE_1_BELOW_ELEVATED),
        extrude2 = reliefHsl(baseHue, s, steps.raised - ReliefLadder.EXTRUDE_2_BELOW_ELEVATED),
        extrude3 = reliefHsl(baseHue, s, steps.raised - ReliefLadder.EXTRUDE_3_BELOW_ELEVATED),
        accent = accent,
        accentWall = reliefHsl(a.hue, a.saturation, (a.lightness * 0.55f).coerceIn(0.08f, 0.40f)),
        accentRim = reliefHsl(a.hue, a.saturation * 0.85f, (a.lightness + 0.25f).coerceIn(0.70f, 0.88f))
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
    AppThemeStyle.STUDIO_EQ -> ReliefHifi
    AppThemeStyle.SERENE_M3 -> reliefTokensFrom(SereneBackground, SereneAccent)
    AppThemeStyle.OLD_MONEY -> reliefTokensFrom(OldMoneyBackground, OldMoneyAccent)
    AppThemeStyle.SPACE -> reliefTokensFrom(SpaceBackground, SpaceAccent)
    AppThemeStyle.AURORA_BOREALIS -> reliefTokensFrom(BorealBackground, borealPhaseAccent(auroraPhase))
    AppThemeStyle.RETRO_HARDWARE -> reliefTokensFrom(RetroChassis, RetroAmber)
    AppThemeStyle.SYNTHWAVE_NOIR -> ReliefSynthwave
    AppThemeStyle.SUBZERO_CARTOGRAPHY -> ReliefSubzero
}

internal val LocalReliefTokens = compositionLocalOf { ReliefNeutralDark }

@Composable
internal fun rememberReliefTokens(style: AppThemeStyle, auroraPhase: Int = 0): ReliefTokens = remember(style, auroraPhase) { reliefTokensFor(style, auroraPhase) }

// ---------------------------------------------------------------------------------------------
// Primitif gambar (spesifikasi bagian 3-4). Semua padat, 0 blur; bentuk bebas (spesifikasi sengaja tanpa radius).
// ---------------------------------------------------------------------------------------------

/** Dinding ekstrusi dari yang paling dekat permukaan ke yang terjauh (urutan `box-shadow` spesifikasi); tiap lapis = (1, 1) dp. */
internal fun reliefRaisedLayers(t: ReliefTokens): List<Color> =
    List(CARD_WALL_DP + 1) { lerp(t.raisedBg, Color.Black, 0.24f + 0.36f * it / CARD_WALL_DP) }

/** Muka kartu cembung landai (Batch 470): bahu atas sedikit terang, kaki sedikit gelap. */
internal fun reliefCardStops(t: ReliefTokens): List<Pair<Float, Color>> = listOf(
    0f to lerp(t.raisedBg, Color.White, 0.16f),
    0.18f to lerp(t.raisedBg, Color.White, 0.05f),
    0.60f to t.raisedBg,
    1f to lerp(t.raisedBg, Color.Black, 0.20f)
)

private const val CARD_WALL_DP = 4

/** Batch 471: bayangan kontak kartu (geser dp ke alpha hitam), terjauh dulu. */
private val CARD_CONTACT_STEPS = listOf(8f to 0.14f, 6.5f to 0.24f)

internal fun reliefTactileLayers(t: ReliefTokens): List<Color> = listOf(t.extrude1, t.extrude2, t.rimLight)

/** Aksen: dinding sewarna aksen, ujung tetap dikunci rim terang. */
internal fun reliefAccentLayers(t: ReliefTokens, depth: Int): List<Color> = List(depth - 1) { t.accentWall } + t.rimLight

/** Lempeng datar berstrata: dinding lurus dengan satu lapis teal (strata batimetri), dasar dikunci rim terang (vertikal, X = 0). */
internal fun reliefFlatLayers(t: ReliefTokens): List<Color> =
    listOf(t.extrude1, t.extrude2, t.accentWall, t.extrude3, t.extrude3, t.rimLight)

/** Tombol datar: dinding pendek berstrata. */
internal fun reliefFlatTactileLayers(t: ReliefTokens): List<Color> = listOf(t.extrude2, t.accentWall, t.extrude3, t.rimLight)

private val FLAT_CONTACT_STEPS = listOf(9f to 0.20f, 7.5f to 0.34f)
private const val CARD_CONTOUR_ALPHA = 0.085f

/** Kartu Subzero: muka datar berkontur di pojok, bibir es di tepi atas, dinding berstrata, bayangan kontak. */
private fun CacheDrawScope.buildChartSlab(path: Path, t: ReliefTokens): ReliefSlab {
    val d = 1.dp.toPx()
    val big = size.width >= CHART_MIN_WIDTH_DP * d && size.height >= CHART_MIN_HEIGHT_DP * d
    return ReliefSlab(
        path, t.raisedBg, t.rimLight, reliefFlatLayers(t), d, EDGE_DP.dp.toPx(),
        lights = listOf(reliefBand(path, 1.5f * d, t.accentRim.copy(alpha = 0.55f))),
        contact = FLAT_CONTACT_STEPS.map { (depthDp, alpha) -> depthDp * d to Color.Black.copy(alpha = alpha) },
        contours = if (big) bathymetryContours(Offset(size.width * 0.92f, size.height * 0.20f), 9, 12f * d) else null,
        contourColor = t.accentRim.copy(alpha = CARD_CONTOUR_ALPHA)
    )
}

/** Garis kontur kedalaman: cincin tak beraturan konsentris. Dipakai rongga, muka kartu, dan latar (dibangun di cache gambar). */
internal fun bathymetryContours(center: Offset, loops: Int, spacing: Float, firstLoop: Int = 1, every: Int = 1): Path {
    val path = Path()
    var k = firstLoop
    while (k <= loops) {
        val radius = k * spacing
        for (i in 0..CHART_SEGMENTS) {
            val angle = (i % CHART_SEGMENTS) * (2.0 * Math.PI / CHART_SEGMENTS)
            val wobble = 1.0 + 0.14 * kotlin.math.sin(3 * angle + k * 0.5) + 0.07 * kotlin.math.cos(5 * angle)
            val x = center.x + (radius * wobble * kotlin.math.cos(angle) * 1.35).toFloat()
            val y = center.y + (radius * wobble * kotlin.math.sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        k += every
    }
    return path
}

/** Blok aksen datar: tiga dinding Deep Fjord lalu kunci Glacial Ice (`.sc-accent-raised`). */
internal fun reliefFlatAccentLayers(t: ReliefTokens): List<Color> = List(3) { t.accentWall } + t.accentRim

/** Permukaan cembung: bahu atas terang, perut gelap, sedikit pantulan balik di tepi bawah. */
internal fun reliefConvexStops(t: ReliefTokens): List<Pair<Float, Color>> = listOf(
    0f to lerp(t.raisedBg, Color.White, 0.28f),
    0.14f to lerp(t.raisedBg, Color.White, 0.15f),
    0.48f to t.raisedBg,
    0.80f to lerp(t.raisedBg, Color.Black, 0.06f),
    1f to lerp(t.raisedBg, Color.White, 0.07f)
)

/** Dinding tebal bilah, dari yang menempel permukaan ke dasar: makin ke bawah makin gelap. */
internal fun reliefWallColors(t: ReliefTokens): List<Color> =
    List(CONVEX_WALL_DP) { lerp(t.raisedBg, Color.Black, 0.34f + 0.36f * it / (CONVEX_WALL_DP - 1)) }

/** Rongga cekung: gelap di bawah bibir atas, memantul terang ke dasar. */
internal fun reliefConcaveStops(t: ReliefTokens): List<Pair<Float, Color>> = listOf(
    0f to lerp(t.raisedBg, Color.Black, 1f),
    0.5f to lerp(t.raisedBg, Color.Black, 0.94f),
    1f to lerp(t.raisedBg, Color.Black, 0.86f)
)

private const val CONVEX_WALL_DP = 10
/** Lebar bibir yang mengepung mulut sumur (gaya terkunci, mockup rev20). */
private const val CAVITY_LIP_DP = 4.5f

/** Ruang bitmap di kiri-kanan dan di bawah bilah untuk bayangan (tanpa ini bayangan terpotong lurus). */
private const val CONVEX_SIDE_DP = 18
private const val CONVEX_EXTENT_DP = 34
private const val FEATHER_STEPS = 32

private const val ACCENT_RAISED_DEPTH = 4
private const val ACCENT_TACTILE_DEPTH = 3
private const val EDGE_DP = 1
private const val PUSH_SHIFT_DP = 2
private const val PUSH_INSET_DP = 3
private const val WELL_INSET_DP = 3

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

/** Lempeng timbul siap gambar: ekstrusi padat + permukaan + rim kontur ([border] null = tanpa bingkai). */
private class ReliefSlab(
    val path: Path,
    val fill: Color,
    val border: Color?,
    val layers: List<Color>,
    val stepPx: Float,
    val edgePx: Float,
    val face: Brush? = null,
    val lights: List<ReliefBand> = emptyList(),
    val contact: List<Pair<Float, Color>> = emptyList(),
    val contours: Path? = null,
    val contourColor: Color = Color.Transparent
) {
    val extentPx: Float get() = maxOf(layers.size * stepPx, contact.maxOfOrNull { it.first } ?: 0f)
}

/** Rim dalam selebar [edgePx] yang mengikuti kontur apa pun: goresan 2x lebar, separuh luarnya terpotong klip. */
private fun DrawScope.drawRim(path: Path, color: Color, edgePx: Float) {
    clipPath(path) { drawPath(path, color, style = Stroke(width = edgePx * 2f)) }
}

private fun DrawScope.drawSlab(s: ReliefSlab) {
    for ((dy, color) in s.contact) translate(0f, dy) { drawPath(s.path, color) }
    // Urutan CSS box-shadow: lapis TERJAUH digambar dulu.
    for (i in s.layers.size downTo 1) {
        translate(0f, i * s.stepPx) { drawPath(s.path, s.layers[i - 1]) }
    }
    val face = s.face
    if (face != null) drawPath(s.path, face) else drawPath(s.path, s.fill)
    val contours = s.contours
    if (contours != null) clipPath(s.path) { drawPath(contours, s.contourColor, style = Stroke(width = s.edgePx)) }
    for (light in s.lights) drawPath(light.path, light.color)
    val border = s.border
    if (border != null) drawRim(s.path, border, s.edgePx)
}

/** Bayangan dalam padat: pita = bentuk dikurangi bentuk yang digeser vertikal [shiftPx]; positif = pita atas, negatif = pita bawah. */
private class ReliefBand(val path: Path, val color: Color)

private fun reliefBand(shape: Path, shiftPx: Float, color: Color): ReliefBand {
    val moved = Path().apply { addPath(shape, Offset(0f, shiftPx)) }
    return ReliefBand(Path().apply { op(shape, moved, PathOperation.Difference) }, color)
}

/** Sumur cekung siap gambar: lantai + pita bayangan dalam (urut bawah ke atas) + rim kontur. */
private class ReliefWell(
    val path: Path,
    val floor: Color,
    val bands: List<ReliefBand>,
    val border: Color,
    val edgePx: Float
)

private fun DrawScope.drawWell(wl: ReliefWell) {
    drawPath(wl.path, wl.floor)
    for (band in wl.bands) drawPath(band.path, band.color)
    drawRim(wl.path, wl.border, wl.edgePx)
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
private const val RELIEF_KIND_CONVEX = 5
private const val RELIEF_KIND_CONCAVE = 6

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

    /** Batch 481: hanya membuang referensi cache (tanpa `recycle`): bitmap yang masih dipakai cache gambar komposisi tetap sah. */
    fun clear() = synchronized(map) { map.clear() }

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

/** Batch 481: lepas cache relief saat UI tak terlihat (proses tetap hidup lama karena service foreground). */
internal fun clearReliefBitmapCache() = ReliefBitmapStore.clear()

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

/** Panggang blok gambar yang SAMA dengan jalur langsung ke bitmap. */
private fun CacheDrawScope.renderReliefBitmap(bw: Int, bh: Int, ops: DrawScope.() -> Unit): ImageBitmap {
    val bmp = ImageBitmap(bw, bh, ImageBitmapConfig.Argb8888)
    CanvasDrawScope().draw(this, layoutDirection, GfxCanvas(bmp), Size(bw.toFloat(), bh.toFloat()), ops)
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
    border: Color,
    layers: List<Color>
): ReliefSlab = ReliefSlab(
    outline.toReliefPath(), fill, border.takeIf { reliefFramed(outline) }, layers, 1.dp.toPx(), EDGE_DP.dp.toPx()
)

/** Lempeng kartu: muka bergradasi + kilau atas dan bawah saja (tanpa bingkai samping, aturan Batch 460) + dinding menggelap. */
private fun CacheDrawScope.buildCardSlab(path: Path, t: ReliefTokens): ReliefSlab {
    val rim = 1.2.dp.toPx()
    return ReliefSlab(
        path, t.raisedBg, null, reliefRaisedLayers(t), 1.dp.toPx(), EDGE_DP.dp.toPx(),
        face = verticalStops(reliefCardStops(t), size.height),
        lights = listOf(
            reliefBand(path, rim, lerp(t.rimLight, Color.White, 0.35f).copy(alpha = 0.75f)),
            reliefBand(path, -rim, t.rimLight.copy(alpha = 0.35f))
        ),
        contact = CARD_CONTACT_STEPS.map { (depthDp, alpha) -> depthDp.dp.toPx() to Color.Black.copy(alpha = alpha) }
    )
}

/** Peta dasar laut di rongga besar: kontur batimetri (7 %), sumur bertingkat lapis dalam, penanda bidik 9 dp. */
private class ReliefChart(val clip: Path, val contours: Path, val step: Path?, val marks: Path?, val linePx: Float)

private const val CHART_MIN_WIDTH_DP = 96
private const val CHART_MIN_HEIGHT_DP = 48
private const val CHART_STEP_MIN_HEIGHT_DP = 64
private const val CHART_CONTOUR_ALPHA = 0.16f
private const val CHART_LOOPS = 7
private const val CHART_SEGMENTS = 48

/** null bila rongga terlalu kecil (trek slider, sakelar, soket ikon): di sana tekstur hanya jadi kotoran. */
private fun CacheDrawScope.buildChart(clip: Path): ReliefChart? {
    val w = size.width
    val h = size.height
    if (w < CHART_MIN_WIDTH_DP.dp.toPx() || h < CHART_MIN_HEIGHT_DP.dp.toPx()) return null
    val d = 1.dp.toPx()
    val contours = bathymetryContours(Offset(w * 0.22f, h * 0.70f), CHART_LOOPS, 13f * d).apply {
        addPath(bathymetryContours(Offset(w * 0.80f, h * 0.15f), CHART_LOOPS, 13f * d))
    }
    val deep = h >= CHART_STEP_MIN_HEIGHT_DP.dp.toPx()
    val step = if (deep) Path().apply { addRect(Rect(4f * d, 5f * d, w - 4f * d, h - 4f * d)) } else null
    val marks = if (deep) {
        Path().apply {
            val arm = 4.5f * d
            for (p in listOf(Offset(11f * d, 12f * d), Offset(w - 11f * d, h - 11f * d))) {
                moveTo(p.x - arm, p.y)
                lineTo(p.x + arm, p.y)
                moveTo(p.x, p.y - arm)
                lineTo(p.x, p.y + arm)
            }
        }
    } else {
        null
    }
    return ReliefChart(clip, contours, step, marks, d)
}

private fun DrawScope.drawChart(c: ReliefChart, t: ReliefTokens) {
    val hair = Stroke(width = c.linePx)
    clipPath(c.clip) {
        drawPath(c.contours, t.accentRim.copy(alpha = CHART_CONTOUR_ALPHA), style = hair)
        val step = c.step
        if (step != null) {
            translate(0f, c.linePx) { drawPath(step, t.rimLight.copy(alpha = 0.55f), style = hair) }
            drawPath(step, t.rimDark, style = hair)
        }
        val marks = c.marks
        if (marks != null) drawPath(marks, t.rimLight, style = hair)
    }
}

/** [deepColor] non-null = lapis bayangan kedua 1 dp lebih dalam dari [insetDp] (`.z-recessed`); null = keadaan tekan (`.z-tactile:active`).
 *  Geseran ditambah [EDGE_DP] karena rim menutup 1 dp terluar, seperti `inset box-shadow` CSS yang mulai di dalam border. */
private fun CacheDrawScope.buildWell(
    path: Path,
    floor: Color,
    shade: Color,
    deepColor: Color?,
    border: Color,
    insetDp: Int
): ReliefWell {
    val edge = EDGE_DP.dp.toPx()
    val bands = buildList {
        add(reliefBand(path, -(edge * 2f), border))
        if (deepColor != null) add(reliefBand(path, (insetDp + 1).dp.toPx() + edge, deepColor))
        add(reliefBand(path, insetDp.dp.toPx() + edge, shade))
    }
    return ReliefWell(path, floor, bands, border, edge)
}

private fun verticalStops(stops: List<Pair<Float, Color>>, heightPx: Float): Brush =
    Brush.verticalGradient(colorStops = stops.toTypedArray(), startY = 0f, endY = heightPx)

/** Redup di kedua ujung (bentuk silinder): [edge] di tepi, [mid] di bahu, hilang sebelum 11 % lebar. */
private fun sideShade(edge: Float, mid: Float, widthPx: Float): Brush = Brush.horizontalGradient(
    0f to Color.Black.copy(alpha = edge),
    0.04f to Color.Black.copy(alpha = mid),
    0.11f to Color.Transparent,
    0.89f to Color.Transparent,
    0.96f to Color.Black.copy(alpha = mid),
    1f to Color.Black.copy(alpha = edge),
    startX = 0f,
    endX = widthPx
)

/** Bayangan lunak tanpa filter: isi + banyak goresan tipis makin lebar, sehingga tepinya memudar menerus (bagian dalam tertutup badan). */
private fun DrawScope.drawFeather(path: Path, dy: Float, spread: Float, peak: Float) {
    val color = Color.Black.copy(alpha = peak / FEATHER_STEPS * 1.6f)
    translate(0f, dy) {
        drawPath(path, color)
        for (step in 1..FEATHER_STEPS) drawPath(path, color, style = Stroke(width = spread * 2f * step / FEATHER_STEPS))
    }
}

/** Lempeng CEMBUNG (bilah tab): dua bayangan lunak, dinding tebal satu keluarga warna, muka melengkung yang tepi bawahnya melebur
 *  ke dinding (tanpa garis), satin atas. Rim hanya di atas (aturan Batch 460). Dipanggang sekali; menggambar di luar elemen. */
internal fun Modifier.reliefConvex(tokens: ReliefTokens, shape: Shape): Modifier =
    reliefDraw("convex", tokens, shape) {
        val path = reliefPath(shape)
        val walls = if (tokens.flat) reliefFlatLayers(tokens) else reliefWallColors(tokens)
        val d = 1.dp.toPx()
        val side = ceil(CONVEX_SIDE_DP * d)
        val stops = reliefConvexStops(tokens)
        val face = verticalStops(stops, size.height)
        val faceFoot = stops.last().second
        val sides = sideShade(0.36f, 0.15f, size.width)
        val rim = verticalStops(
            listOf(0f to Color.White.copy(alpha = 0.48f), 0.26f to Color.Transparent, 1f to Color.Transparent),
            size.height
        )
        // Satin: tiga lapis pil sepusat beralpha kecil, tepinya lunak.
        val satin = verticalStops(
            listOf(0f to Color.White.copy(alpha = 0.080f), 0.22f to Color.White.copy(alpha = 0.035f), 0.42f to Color.Transparent),
            size.height
        )
        val satinLayers = List(3) { k ->
            val insetX = size.height * 0.20f + k * 2f * d
            val top = 2f * d + k * 0.6f * d
            val bottom = size.height * 0.40f - k * 0.6f * d
            Path().apply {
                addRoundRect(RoundRect(Rect(insetX, top, size.width - insetX, bottom), CornerRadius((bottom - top) / 2f)))
            }
        }
        val ops: DrawScope.() -> Unit = {
            if (!tokens.flat) {
                drawFeather(path, 16f * d, 15f * d, 0.34f)
                drawFeather(path, (CONVEX_WALL_DP + 1) * d, 4.5f * d, 0.50f)
            }
            for (i in walls.size downTo 1) translate(0f, i * d) { drawPath(path, walls[i - 1]) }
            if (tokens.flat) {
                drawPath(path, tokens.raisedBg)
                drawRim(path, tokens.rimLight, EDGE_DP * d)
            } else {
                for (k in 3 downTo 1) translate(0f, k * 0.5f * d) { drawPath(path, faceFoot.copy(alpha = 0.22f)) }
                drawPath(path, face)
                drawPath(path, sides)
                for (layer in satinLayers) drawPath(layer, satin)
                clipPath(path) { drawPath(path, rim, style = Stroke(width = 2f * d)) }
            }
        }
        val image = bakeRelief(
            RELIEF_KIND_CONVEX, shape, tokens, false, 0, density, layoutDirection,
            size.width + side * 2f, size.height + CONVEX_EXTENT_DP * d
        ) { bw, bh -> renderReliefBitmap(bw, bh) { translate(side, 0f) { ops() } } }
        if (image != null) onDrawBehind { drawImage(image, topLeft = Offset(-side, 0f)) } else onDrawBehind(ops)
    }

/** Pendar elips lunak: gradasi radial yang dipipihkan (tanpa filter kabur). */
private fun DrawScope.drawSoftOval(center: Offset, rx: Float, ry: Float, color: Color) {
    val radius = rx.coerceAtLeast(1f)
    val brush = Brush.radialGradient(
        0f to color,
        0.55f to color.copy(alpha = color.alpha * 0.6f),
        1f to color.copy(alpha = 0f),
        center = center,
        radius = radius
    )
    scale(1f, ry / radius, center) { drawCircle(brush, radius, center) }
}

/** Sumur CEKUNG (tab terpilih): bibir lebar [CAVITY_LIP_DP] mengepung mulut sumur (gelap di atas, terang di bawah) dengan pantulan
 *  tipis di busur bawah; di dalamnya SATU lantai gelap (tanpa cincin kedua), bayangan halus di atas, pendar dan bilah aksen.
 *  Seluruhnya di dalam batas elemen. */
internal fun Modifier.reliefConcave(tokens: ReliefTokens, shape: Shape): Modifier =
    reliefDraw("concave", tokens, shape) {
        val path = reliefPath(shape)
        val d = 1.dp.toPx()
        val w = size.width
        val h = size.height
        val lip = CAVITY_LIP_DP * d
        val holeW = (w - lip * 2f).coerceAtLeast(1f)
        val holeH = (h - lip * 2f).coerceAtLeast(1f)
        val hole = Path().apply {
            addPath(shape.createOutline(Size(holeW, holeH), layoutDirection, this@reliefDraw).toReliefPath(), Offset(lip, lip))
        }
        val bevel = verticalStops(
            listOf(
                0f to lerp(tokens.raisedBg, Color.Black, 0.70f),
                0.45f to lerp(tokens.raisedBg, Color.Black, 0.30f),
                1f to lerp(tokens.raisedBg, Color.White, 0.30f)
            ),
            h
        )
        val glint = verticalStops(
            listOf(0f to Color.Transparent, 0.72f to Color.Transparent, 1f to Color.White.copy(alpha = 0.38f)),
            h
        )
        val floor = Brush.verticalGradient(
            colorStops = reliefConcaveStops(tokens).toTypedArray(), startY = lip, endY = lip + holeH
        )
        val mid = w / 2f
        val holeBottom = lip + holeH
        val barWidth = holeW * 0.23f
        val barTop = holeBottom - 5.5f * d
        val barHeight = 1.7f * d
        val ops: DrawScope.() -> Unit = {
            drawPath(path, bevel)
            clipPath(path) { drawPath(path, glint, style = Stroke(width = 1.4f * d)) }
            drawPath(hole, floor)
            clipPath(hole) {
                drawSoftOval(Offset(mid, lip - 2.5f * d), holeW * 0.66f, holeH * 0.38f, Color.Black.copy(alpha = 0.85f))
                drawSoftOval(Offset(mid, holeBottom - 2f * d), holeW * 0.46f, holeH * 0.38f, tokens.accent.copy(alpha = 0.24f))
                drawSoftOval(Offset(mid, holeBottom - 0.3f * d), holeW * 0.32f, 1.4f * d, Color.White.copy(alpha = 0.10f))
            }
            for (k in 3 downTo 1) {
                val grow = k * d
                drawRoundRect(
                    tokens.accent.copy(alpha = 0.07f), Offset(mid - barWidth / 2f - grow, barTop - grow),
                    Size(barWidth + grow * 2f, barHeight + grow * 2f), CornerRadius(barHeight / 2f + grow)
                )
            }
            drawRoundRect(
                lerp(tokens.accent, Color.Black, 0.06f), Offset(mid - barWidth / 2f, barTop),
                Size(barWidth, barHeight), CornerRadius(barHeight / 2f)
            )
        }
        val image = bakeRelief(RELIEF_KIND_CONCAVE, shape, tokens, false, 0, density, layoutDirection, w, h) { bw, bh ->
            renderReliefBitmap(bw, bh, ops)
        }
        if (image != null) onDrawBehind { drawImage(image) } else onDrawBehind(ops)
    }

/** (1) ELEVATED SLAB (+Z) dan (2) ACCENT SLAB: permukaan timbul + rim kontur + ekstrusi padat vertikal 5 lapis (aksen: 4 lapis).
 *  Ekstrusi menggambar 4-5 dp DI LUAR batas bawah elemen — pemanggil menyediakan ruang (padding) dan tidak memotongnya (`clip`). */
internal fun Modifier.reliefRaised(tokens: ReliefTokens, shape: Shape, accent: Boolean = false): Modifier =
    reliefDraw("raised", tokens, shape, accent) {
        val slab = if (accent) {
            val walls = if (tokens.flat) reliefFlatAccentLayers(tokens) else reliefAccentLayers(tokens, ACCENT_RAISED_DEPTH)
            buildSlab(reliefOutline(shape), tokens.accent, tokens.accentRim, walls)
        } else if (tokens.flat) {
            buildChartSlab(reliefPath(shape), tokens)
        } else {
            buildCardSlab(reliefPath(shape), tokens)
        }
        // Batch 378: dipanggang ke 1 bitmap (+ ruang ekstrusi di bawah); fallback = gambar path langsung.
        val image = bakeRelief(
            RELIEF_KIND_SLAB, shape, tokens, accent, 0, density, layoutDirection,
            size.width + 1f, size.height + slab.extentPx + 1f
        ) { bw, bh -> renderReliefBitmap(bw, bh) { drawSlab(slab) } }
        if (image != null) onDrawBehind { drawImage(image) } else onDrawBehind { drawSlab(slab) }
    }

/** (3) RECESSED WELL (-Z) dan (4) ACCENT WELL: lantai cekung + bibir kiri-atas gelap + bibir kanan-bawah terang + bayangan dalam padat
 *  ([insetDp], bawaan 3 dp; Batch 373: trek slider dan lintasan switch yang tipis memakai 2-3 dp supaya sumurnya tidak tertelan bayangan dalam). */
internal fun Modifier.reliefRecessed(
    tokens: ReliefTokens,
    shape: Shape,
    accent: Boolean = false,
    insetDp: Int = WELL_INSET_DP
): Modifier =
    reliefDraw("recessed", tokens, shape, accent, insetDp) {
        val well = if (accent) {
            buildWell(reliefPath(shape), tokens.accent, tokens.accentWall, tokens.accentWall, tokens.accentRim, insetDp)
        } else {
            buildWell(reliefPath(shape), tokens.recessedBg, tokens.rimDark, tokens.extrude3, tokens.rimLight, insetDp)
        }
        val chart = if (tokens.flat && !accent) buildChart(well.path) else null
        val ops: DrawScope.() -> Unit = {
            drawWell(well)
            if (chart != null) drawChart(chart, tokens)
        }
        // Batch 378: dipanggang ke 1 bitmap seukuran elemen; fallback = gambar path langsung.
        val image = bakeRelief(
            RELIEF_KIND_WELL, shape, tokens, accent, insetDp, density, layoutDirection, size.width, size.height
        ) { bw, bh -> renderReliefBitmap(bw, bh, ops) }
        if (image != null) onDrawBehind { drawImage(image) } else onDrawBehind(ops)
    }

/** (5) TACTILE PUSH ELEMENT (+Z <-> -Z): diam = timbul dgn ekstrusi 3 dp; ditekan = turun 2 dp lalu cekung dgn bayangan dalam 3 dp
 *  (isi konten ikut bergeser, seperti `transform: translateY(2px)` spesifikasi). [pressed] dibaca di fase GAMBAR (bukan komposisi),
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
            buildSlab(outline, tokens.accent, tokens.accentRim, reliefAccentLayers(tokens, ACCENT_TACTILE_DEPTH))
        } else {
            val walls = if (tokens.flat) reliefFlatTactileLayers(tokens) else reliefTactileLayers(tokens)
            buildSlab(outline, tokens.raisedBg, tokens.rimLight, walls)
        }
        val down = if (accent) {
            buildWell(path, tokens.accent, tokens.accentWall, null, tokens.accentRim, PUSH_INSET_DP)
        } else {
            buildWell(path, tokens.recessedBg, tokens.rimDark, null, tokens.rimLight, PUSH_INSET_DP)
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
            widthPx + 1f, heightPx + rest.extentPx + 1f
        ) { bw, bh -> renderReliefBitmap(bw, bh) { drawSlab(rest) } }
        val downHolder = arrayOfNulls<ImageBitmap>(1)
        val downTried = BooleanArray(1)
        val cacheScope = this
        onDrawWithContent {
            if (held || pressed.value) {
                if (!downTried[0]) {
                    downTried[0] = true
                    downHolder[0] = bakeRelief(
                        RELIEF_KIND_PUSH_DOWN, shape, tokens, accent, PUSH_INSET_DP, densityPx, direction, widthPx, heightPx
                    ) { bw, bh -> cacheScope.renderReliefBitmap(bw, bh) { drawWell(down) } }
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
                drawRect(tokens.rimDark, topLeft = Offset.Zero, size = Size(size.width, 2.dp.toPx()))
                drawRect(tokens.rimLight, topLeft = Offset(0f, 2.dp.toPx()), size = Size(size.width, 1.dp.toPx()))
            }
    )
}
