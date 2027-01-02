package com.audioenhancer.booster

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.size
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.min
import kotlin.math.roundToInt

/** Tema bawaan (Obsidian Tide) dikenali dari ornamen pasangnya. */
internal val SkeuTokens.isObsidian: Boolean get() = depth?.ornament?.kind == DepthOrnamentKind.TIDE

/** Aurora Glass (kaca patri) dikenali dari ornamen lancetnya. */
internal val SkeuTokens.isAurora: Boolean get() = depth?.ornament?.kind == DepthOrnamentKind.LANCET

/** Misty Pine dikenali dari ornamen ranting pinusnya. */
internal val SkeuTokens.isPine: Boolean get() = depth?.ornament?.kind == DepthOrnamentKind.SPRIG

internal val SkeuTokens.hasArt: Boolean get() = isObsidian || isAurora || isPine

/** Padanan hutan pinus tiap aset. */
private val PINE_ART = mapOf(
    R.drawable.obs_art_basalt to R.drawable.pine_art_basalt,
    R.drawable.obs_art_bass to R.drawable.pine_art_bass,
    R.drawable.obs_art_gem to R.drawable.pine_art_gem,
    R.drawable.obs_art_header to R.drawable.pine_art_header,
    R.drawable.obs_art_knob to R.drawable.pine_art_knob,
    R.drawable.obs_art_power to R.drawable.pine_art_power,
    R.drawable.obs_art_stones to R.drawable.pine_art_stones,
    R.drawable.obs_tile_auto to R.drawable.pine_tile_auto,
    R.drawable.obs_tile_backup to R.drawable.pine_tile_backup,
    R.drawable.obs_tile_battery to R.drawable.pine_tile_battery,
    R.drawable.obs_tile_controls to R.drawable.pine_tile_controls,
    R.drawable.obs_tile_core to R.drawable.pine_tile_core,
    R.drawable.obs_tile_dump to R.drawable.pine_tile_dump,
    R.drawable.obs_tile_engine to R.drawable.pine_tile_engine,
    R.drawable.obs_tile_explain to R.drawable.pine_tile_explain,
    R.drawable.obs_tile_log to R.drawable.pine_tile_log,
    R.drawable.obs_tile_optional to R.drawable.pine_tile_optional,
    R.drawable.obs_tile_phase to R.drawable.pine_tile_phase,
    R.drawable.obs_tile_presets to R.drawable.pine_tile_presets,
    R.drawable.obs_tile_retro to R.drawable.pine_tile_retro,
    R.drawable.obs_tile_stats to R.drawable.pine_tile_stats,
    R.drawable.obs_tile_style to R.drawable.pine_tile_style,
    R.drawable.obs_tile_wallpaper to R.drawable.pine_tile_wallpaper,
    R.drawable.obs_tile_widget to R.drawable.pine_tile_widget,
)

/** Padanan kaca patri tiap aset; call site cukup menyebut aset Obsidian. */
private val AURORA_ART = mapOf(
    R.drawable.obs_art_power to R.drawable.ag_art_power,
    R.drawable.obs_art_bass to R.drawable.ag_art_bass,
    R.drawable.obs_art_basalt to R.drawable.ag_art_basalt,
    R.drawable.obs_art_stones to R.drawable.ag_art_stones,
    R.drawable.obs_art_header to R.drawable.ag_art_header,
    R.drawable.obs_art_knob to R.drawable.ag_art_knob,
    R.drawable.obs_art_gem to R.drawable.ag_art_gem,
    R.drawable.obs_tile_auto to R.drawable.ag_tile_auto,
    R.drawable.obs_tile_backup to R.drawable.ag_tile_backup,
    R.drawable.obs_tile_battery to R.drawable.ag_tile_battery,
    R.drawable.obs_tile_controls to R.drawable.ag_tile_controls,
    R.drawable.obs_tile_core to R.drawable.ag_tile_core,
    R.drawable.obs_tile_dump to R.drawable.ag_tile_dump,
    R.drawable.obs_tile_engine to R.drawable.ag_tile_engine,
    R.drawable.obs_tile_explain to R.drawable.ag_tile_explain,
    R.drawable.obs_tile_log to R.drawable.ag_tile_log,
    R.drawable.obs_tile_optional to R.drawable.ag_tile_optional,
    R.drawable.obs_tile_phase to R.drawable.ag_tile_phase,
    R.drawable.obs_tile_presets to R.drawable.ag_tile_presets,
    R.drawable.obs_tile_retro to R.drawable.ag_tile_retro,
    R.drawable.obs_tile_stats to R.drawable.ag_tile_stats,
    R.drawable.obs_tile_style to R.drawable.ag_tile_style,
    R.drawable.obs_tile_wallpaper to R.drawable.ag_tile_wallpaper,
    R.drawable.obs_tile_widget to R.drawable.ag_tile_widget,
)

private fun SkeuTokens.artFor(@DrawableRes art: Int): Int? = when {
    isObsidian -> art
    isAurora -> AURORA_ART[art]
    isPine -> PINE_ART[art]
    else -> null
}

/** Pecahan kaca di kedua ujung tombol utama; lebar tiap keping sengaja berbeda, tengahnya bebas untuk label. */
internal fun Modifier.auroraKeyFace(): Modifier = drawWithCache {
    val colors = listOf(0xFF4FE3C1, 0xFF56B8FF, 0xFF9B7BFF, 0xFFFF8FC7, 0xFFFFD27A, 0xFF7DF0A0).map { Color(it) }
    val unit = size.height / 40f
    val lean = 7 * unit
    fun pane(from: Float, to: Float) = Path().apply {
        moveTo(from + lean, 0f)
        lineTo(to + lean, 0f)
        lineTo(to, size.height)
        lineTo(from, size.height)
        close()
    }
    val left = listOf(-8f, 6f, 15f, 30f).map { it * unit }
    val right = listOf(34f, 21f, 14f, -6f).map { size.width - it * unit }
    val panes = (left.zipWithNext() + right.zipWithNext()).map { pane(it.first, it.second) }
    val came = Stroke(width = 2.dp.toPx())
    onDrawBehind {
        panes.forEachIndexed { i, pane ->
            drawPath(pane, colors[i])
            drawPath(pane, Color(0xFF05070F), style = came)
        }
    }
}

/** Muka tombol utama Misty Pine: mint mengilap dengan bibir terang. */
internal fun Modifier.pineKeyFace(): Modifier = drawWithCache {
    val face = Brush.verticalGradient(listOf(Color(0xFF80E8B6), Color(0xFF1E8E66)))
    val gloss = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.38f), Color.Transparent), endY = size.height * 0.45f)
    onDrawBehind {
        drawRect(face)
        drawRect(gloss)
    }
}

internal val PineSapBrush = Brush.verticalGradient(listOf(Color(0xFFC4FFE4), Color(0xFF36C48E)))

internal val AuroraSpectrumBrush = Brush.horizontalGradient(
    listOf(Color(0xFF4FE3C1), Color(0xFF56B8FF), Color(0xFF9B7BFF), Color(0xFFFF8FC7), Color(0xFFFFD27A))
)

/** Panel bersiku pahatan, koordinat sama dengan pratinjau yang di-ACC (dp). */
internal val ObsidianPanelShape = GenericShape { size, _ ->
    val d = min(size.width / 332f, size.height / 62f).coerceAtMost(3f)
    val w = size.width
    val h = size.height
    moveTo(18 * d, 0f)
    lineTo(w - 34 * d, d)
    lineTo(w, 22 * d)
    lineTo(w - 2 * d, h - 12 * d)
    lineTo(w - 18 * d, h)
    lineTo(26 * d, h - d)
    lineTo(0f, h - 20 * d)
    lineTo(d, 14 * d)
    close()
}

/**
 * Gambar adegan (aset diekspor 1:1 dari pratinjau SVG) di belakang isi; hanya tema Obsidian.
 * [width] null = selebar elemen. Statis: tanpa animasi atau blur saat gambar.
 */
@Composable
internal fun Modifier.obsidianArt(@DrawableRes art: Int, align: Alignment, width: Dp? = null): Modifier {
    val themed = LocalSkeuTokens.current.artFor(art) ?: return this
    val painter = painterResource(themed)
    return drawWithContent {
        val artWidth = min(width?.toPx() ?: size.width, size.width)
        val source = painter.intrinsicSize
        val art2 = Size(artWidth, artWidth * source.height / source.width)
        val at = align.align(
            IntSize(art2.width.roundToInt(), art2.height.roundToInt()),
            IntSize(size.width.roundToInt(), size.height.roundToInt()),
            layoutDirection
        )
        translate(at.x.toFloat(), at.y.toFloat()) { with(painter) { draw(art2) } }
        drawContent()
    }
}

/** Gambar di slot tata letak sendiri, sehingga tak pernah berbagi ruang dengan teks. */
@Composable
internal fun ObsidianSlot(@DrawableRes art: Int, width: Dp, height: Dp) {
    val themed = LocalSkeuTokens.current.artFor(art) ?: return
    Image(painterResource(themed), contentDescription = null, modifier = Modifier.size(width, height))
}

/** Baris gambar tersendiri di bawah isi kartu. */
@Composable
internal fun ObsidianArtBand(@DrawableRes art: Int, height: Dp = 52.dp, align: Alignment = Alignment.Center) {
    val themed = LocalSkeuTokens.current.artFor(art) ?: return
    Box(Modifier.fillMaxWidth().height(height), contentAlignment = align) {
        Image(painterResource(themed), contentDescription = null, modifier = Modifier.height(height))
    }
}

/** Satu formasi berbeda untuk tiap ubin, dikenali dari judulnya. */
private val OBSIDIAN_TILE_ART = listOf(
    R.string.presets_title to R.drawable.obs_tile_presets,
    R.string.controls_title to R.drawable.obs_tile_controls,
    R.string.dynamic_color_title to R.drawable.obs_tile_wallpaper,
    R.string.tampilan_style_title to R.drawable.obs_tile_style,
    R.string.widget_skin_title to R.drawable.obs_tile_widget,
    R.string.aurora_phase_title to R.drawable.obs_tile_phase,
    R.string.retro_preset_title to R.drawable.obs_tile_retro,
    R.string.bantuan_battery_title to R.drawable.obs_tile_battery,
    R.string.bantuan_dump_title to R.drawable.obs_tile_dump,
    R.string.see_full_explanation to R.drawable.obs_tile_explain,
    R.string.perm_dash_group_core to R.drawable.obs_tile_core,
    R.string.perm_dash_group_optional to R.drawable.obs_tile_optional,
    R.string.perm_dash_group_auto to R.drawable.obs_tile_auto,
    R.string.perm_dash_group_engine to R.drawable.obs_tile_engine,
    R.string.settings_backup_section_title to R.drawable.obs_tile_backup,
    R.string.settings_debuglog_section_title to R.drawable.obs_tile_log,
    R.string.settings_stats_section_title to R.drawable.obs_tile_stats,
)

@Composable
internal fun ObsidianTileArt(title: String, compact: Boolean) {
    if (!LocalSkeuTokens.current.hasArt) return
    val context = LocalContext.current
    val art = remember(title) { OBSIDIAN_TILE_ART.firstOrNull { context.getString(it.first) == title }?.second } ?: return
    val side = if (compact) 36.dp else 48.dp
    ObsidianSlot(art, side, side)
}

/** Tombol utama pahatan. */
internal val ObsidianKeyShape = GenericShape { size, _ ->
    val d = size.height / 40f
    val w = size.width
    val h = size.height
    moveTo(16 * d, 0f)
    lineTo(w - 16 * d, 0f)
    lineTo(w, 12 * d)
    lineTo(w - 14 * d, h)
    lineTo(10 * d, h)
    lineTo(0f, 24 * d)
    close()
}

/** Segi enam runcing: tombol sekunder dan trek slider. */
internal val ObsidianHexShape = GenericShape { size, _ ->
    val d = size.height / 24f
    val w = size.width
    val h = size.height
    moveTo(12 * d, 0f)
    lineTo(w - 12 * d, 0f)
    lineTo(w, 12 * d)
    lineTo(w - 12 * d, h)
    lineTo(12 * d, h)
    lineTo(0f, 12 * d)
    close()
}

/** Lintasan sakelar 48x26 pratinjau. */
internal val ObsidianSwitchShape = GenericShape { size, _ ->
    val d = size.height / 26f
    val w = size.width
    val h = size.height
    moveTo(9 * d, 0f)
    lineTo(w - 8 * d, 0f)
    lineTo(w, 13 * d)
    lineTo(w - 9 * d, h)
    lineTo(8 * d, h)
    lineTo(0f, 13 * d)
    close()
}

internal val ObsidianEmber = Color(0xFFFF7A3D)
internal val ObsidianHot = Color(0xFFFFD08A)
internal val ObsidianLava = Brush.verticalGradient(listOf(Color(0xFFFFB060), Color(0xFFE0481C)))

/** Muka tombol: lava + dua pantulan (utama) atau bibir kaca (sekunder), sesuai pratinjau. */
internal fun Modifier.obsidianKeyFace(primary: Boolean): Modifier = drawWithCache {
    val w = size.width
    val d = size.height / 40f
    val left = Path().apply {
        moveTo(16 * d, 0f)
        lineTo(w * 0.32f, 0f)
        lineTo(w * 0.17f, size.height)
        lineTo(10 * d, size.height)
        lineTo(0f, 24 * d)
        close()
    }
    val right = Path().apply {
        moveTo(w * 0.71f, 0f)
        lineTo(w - 16 * d, 0f)
        lineTo(w, 12 * d)
        lineTo(w - 14 * d, size.height)
        lineTo(w * 0.85f, size.height)
        close()
    }
    val rim = ObsidianHexShape.createOutline(size, layoutDirection, this)
    val stroke = Stroke(width = 1.2.dp.toPx())
    onDrawBehind {
        if (primary) {
            drawRect(ObsidianLava)
            drawPath(left, Color.White.copy(alpha = 0.22f))
            drawPath(right, Color.White.copy(alpha = 0.12f))
        } else {
            drawOutline(rim, Color(0xFFB9B0F0).copy(alpha = 0.65f), style = stroke)
        }
    }
}

/**
 * Wajah lembar bawah: latar tema + gradasi + kilau tepi dipanggang SEKALI ke satu bitmap buram (dipanggang ulang hanya bila ukuran
 * berubah). Ia menggantikan warna wadah, jadi tetap satu lapis gambar.
 */
@Composable
internal fun Modifier.bakedSheetFace(base: Color, light: Color): Modifier {
    val tokens = LocalSkeuTokens.current
    val art = when {
        tokens.isObsidian -> R.drawable.obs_bg
        tokens.isAurora -> R.drawable.ag_bg
        tokens.isPine -> R.drawable.pine_bg
        else -> null
    }
    val resources = LocalContext.current.resources
    val image = remember(art) { art?.let { ImageBitmap.imageResource(resources, it) } }
    // B531: Hi-Fi 78 = pelat navy bersikat + bibir baja (tanpa kilau abu di atas dan dasar hampir hitam).
    val hifi = LocalAppThemeStyle.current == AppThemeStyle.STUDIO_EQ
    return drawWithCache {
        val width = size.width.roundToInt().coerceAtLeast(1)
        val height = size.height.roundToInt().coerceAtLeast(1)
        val baked = ImageBitmap(width, height)
        CanvasDrawScope().draw(this, layoutDirection, Canvas(baked), size) {
            if (hifi) {
                drawHifiFaceplate()
                return@draw
            }
            drawRect(Brush.verticalGradient(listOf(lerp(base, light, 0.16f), base, lerp(base, Color.Black, 0.35f))))
            if (image != null) {
                val scale = maxOf(size.width / image.width, size.height / image.height)
                val dst = IntSize((image.width * scale).roundToInt(), (image.height * scale).roundToInt())
                val at = IntOffset((width - dst.width) / 2, height - dst.height)
                drawImage(image, dstOffset = at, dstSize = dst, alpha = 0.45f)
            }
            drawRect(
                Brush.radialGradient(
                    listOf(light.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width * 0.18f, 0f),
                    radius = size.width * 0.9f
                )
            )
            drawRect(light.copy(alpha = 0.55f), size = Size(size.width, 1.5.dp.toPx()))
            drawRect(
                Brush.verticalGradient(listOf(light.copy(alpha = 0.16f), Color.Transparent), endY = 22.dp.toPx()),
                size = Size(size.width, 22.dp.toPx())
            )
        }
        onDrawBehind { drawImage(baked) }
    }
}

/** Kartu di dalam lembar: hanya bibir terang-gelap (tanpa isian), jadi berdimensi tanpa menambah lapisan di seluruh bidang. */
@Composable
internal fun Modifier.sheetCardEdge(shape: Shape, light: Color): Modifier =
    if (LocalAppThemeStyle.current == AppThemeStyle.STUDIO_EQ) hifiSunkPanel() else drawWithCache {
    val outline = shape.createOutline(size, layoutDirection, this)
    val rim = Brush.verticalGradient(listOf(light.copy(alpha = 0.65f), light.copy(alpha = 0.10f), Color.Black.copy(alpha = 0.70f)))
    val stroke = Stroke(width = 2.dp.toPx())
    onDrawBehind { drawOutline(outline, rim, style = stroke) }
}

private val HifiPlate = listOf(Color(0xFF31426A), Color(0xFF202C47), Color(0xFF192338), Color(0xFF151D30))
private val HifiPanel = listOf(Color(0xFF111928), Color(0xFF162034))
private val HifiPanelLip = Color(0xFF080C15)
private val HifiSteel = Color(0xFFC9D3E6)

/** Pelat depan Hi-Fi 78; hanya dipanggil saat memanggang bitmap lembar (bukan per frame). */
private fun DrawScope.drawHifiFaceplate() {
    drawRect(Brush.verticalGradient(HifiPlate))
    val grain = Color.White.copy(alpha = 0.035f)
    val step = 7.dp.toPx() / 2f
    var y = step
    var shift = 0f
    while (y < size.height) {
        drawLine(grain, Offset(shift, y), Offset(size.width, y), strokeWidth = 1f)
        y += step
        shift = (shift + size.width * 0.37f) % (size.width * 0.6f)
    }
    drawRect(HifiSteel, size = Size(size.width, 2.dp.toPx()))
}

/** Panel cekung di dalam pelat: isian gelap + bibir hitam, sudut 20 dp. */
private fun Modifier.hifiSunkPanel(): Modifier = drawWithCache {
    val radius = CornerRadius(20.dp.toPx())
    val fill = Brush.verticalGradient(HifiPanel)
    val lip = Stroke(width = 2.dp.toPx())
    onDrawBehind {
        drawRoundRect(fill, cornerRadius = radius)
        drawRoundRect(HifiPanelLip, cornerRadius = radius, style = lip)
    }
}
