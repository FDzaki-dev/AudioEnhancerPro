package com.audioenhancer.booster

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

private const val CUT_SIDES = 8
private val GEM_DORMANT = Color(0xFF7A8499)

/**
 * Batu potong oktagon: delapan bidang mahkota + meja, dipisah sekat terang dan diberi tepi gelap supaya lepas dari latar.
 * Digambar DI BAWAH isi (ikon tetap di atas). [vivid] 0..1 = dari batu redup ke warna penuh; [darkTable] = meja gelap untuk ikon.
 * Statis: Path dan warna dibangun sekali per ukuran.
 */
internal fun Modifier.gemCut(
    color: Color,
    vivid: Float = 1f,
    tableRatio: Float = 0.5f,
    fill: Float = 1f,
    darkTable: Boolean = false
): Modifier = drawWithCache {
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = size.minDimension / 2f * fill
    val step = 2f * Math.PI.toFloat() / CUT_SIDES
    fun vertex(i: Int, r: Float) = Offset(center.x + r * cos((i + 0.5f) * step), center.y + r * sin((i + 0.5f) * step))
    fun polygon(points: List<Offset>) = Path().apply {
        moveTo(points[0].x, points[0].y)
        points.drop(1).forEach { lineTo(it.x, it.y) }
        close()
    }
    val outer = List(CUT_SIDES) { vertex(it, radius) }
    val inner = List(CUT_SIDES) { vertex(it, radius * tableRatio) }
    val base = lerp(GEM_DORMANT, color, vivid)
    val facets = List(CUT_SIDES) { i ->
        val j = (i + 1) % CUT_SIDES
        // Cahaya dari kiri-atas.
        val light = -cos((i + 1) * step - Math.PI.toFloat() / 4f)
        val tone = if (light >= 0f) lerp(base, Color.White, 0.15f + 0.55f * light) else lerp(base, Color.Black, -0.5f * light)
        polygon(listOf(outer[i], outer[j], inner[j], inner[i])) to tone
    }
    val rimPath = polygon(outer)
    val tablePath = polygon(inner)
    val table = if (darkTable) lerp(base, Color.Black, 0.72f) else lerp(base, Color.White, 0.28f)
    val seam = lerp(base, Color.White, 0.75f)
    val seamStroke = Stroke(width = 0.8.dp.toPx())
    val rimStroke = Stroke(width = 1.2.dp.toPx())
    val rim = lerp(base, Color.Black, 0.65f)
    onDrawWithContent {
        facets.forEach { (path, tone) -> drawPath(path, tone) }
        drawPath(tablePath, table)
        drawPath(tablePath, seam, style = seamStroke)
        for (i in 0 until CUT_SIDES) drawLine(seam, inner[i], outer[i], strokeWidth = seamStroke.width)
        drawPath(rimPath, rim, style = rimStroke)
        drawContent()
    }
}

/** Sekat potongan di kedua ujung tombol + kilau bibir atas (bingkai potongan zamrud), di luar area label. */
internal fun Modifier.gemSeams(color: Color, alpha: Float = 1f): Modifier = drawWithCache {
    val side = 9.dp.toPx()
    val top = 7.dp.toPx()
    val bottom = size.height - 9.dp.toPx()
    val middle = (top + bottom) / 2f
    val depth = 7.dp.toPx()
    val width = 1.2.dp.toPx()
    val bright = lerp(color, Color.White, 0.65f).copy(alpha = alpha)
    val shade = lerp(color, Color.White, 0.20f).copy(alpha = alpha)
    onDrawWithContent {
        drawContent()
        if (size.width > 4f * side && bottom > top) {
            listOf(side to side + depth, size.width - side to size.width - side - depth).forEach { (edge, tip) ->
                drawLine(bright, Offset(edge, top), Offset(tip, middle), strokeWidth = width)
                drawLine(shade, Offset(tip, middle), Offset(edge, bottom), strokeWidth = width)
                drawLine(shade, Offset(tip, middle), Offset(edge, middle), strokeWidth = width)
            }
            drawLine(bright, Offset(side, top), Offset(size.width - side, top), strokeWidth = width, alpha = 0.5f)
        }
    }
}
