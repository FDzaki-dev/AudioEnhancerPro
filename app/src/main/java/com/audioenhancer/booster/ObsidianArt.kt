package com.audioenhancer.booster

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
    if (!LocalSkeuTokens.current.isObsidian) return this
    val painter = painterResource(art)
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
    if (!LocalSkeuTokens.current.isObsidian) return
    Image(painterResource(art), contentDescription = null, modifier = Modifier.size(width, height))
}

/** Baris gambar tersendiri di bawah isi kartu. */
@Composable
internal fun ObsidianArtBand(@DrawableRes art: Int, height: Dp = 52.dp, align: Alignment = Alignment.Center) {
    if (!LocalSkeuTokens.current.isObsidian) return
    Box(Modifier.fillMaxWidth().height(height), contentAlignment = align) {
        Image(painterResource(art), contentDescription = null, modifier = Modifier.height(height))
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
    if (!LocalSkeuTokens.current.isObsidian) return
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

/** Bilah tab. */
internal val ObsidianBarShape = GenericShape { size, _ ->
    val d = size.height / 36f
    val w = size.width
    val h = size.height
    moveTo(10 * d, 0f)
    lineTo(w - 10 * d, 0f)
    lineTo(w, 10 * d)
    lineTo(w - 10 * d, h)
    lineTo(10 * d, h)
    lineTo(0f, 24 * d)
    close()
}

/** Penanda tab terpilih (empat sisi miring). */
internal val ObsidianTabShape = GenericShape { size, _ ->
    val d = size.height / 32f
    val w = size.width
    val h = size.height
    moveTo(0f, 4 * d)
    lineTo(w - 6 * d, 2 * d)
    lineTo(w, h)
    lineTo(3 * d, h)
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
