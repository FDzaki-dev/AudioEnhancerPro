package com.audioenhancer.booster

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

/** Jalur khusus untuk adegan yang butuh ruang sendiri (kristal menggantung Bass Boost). */
@Composable
internal fun ObsidianArtBand(@DrawableRes art: Int) {
    if (!LocalSkeuTokens.current.isObsidian) return
    Box(Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.Center) {
        Image(painterResource(art), contentDescription = null, modifier = Modifier.height(52.dp))
    }
}
