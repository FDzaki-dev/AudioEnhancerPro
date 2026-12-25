package com.audioenhancer.booster

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/** Letak permata pada elemen yang bisa diaksi. */
internal enum class GemSeat { CENTER, TOP, START }

private val GEM_GOLD = Color(0xFFE2C275)
private val GEM_GOLD_DARK = Color(0xFF7A5B22)
private const val GEM_SIDES = 8
private const val GEM_TABLE_RATIO = 0.48f

/**
 * Permata bersegi delapan berdudukan emas. Statis: seluruh Path dan warna dibangun sekali per ukuran di cache gambar
 * (tanpa animasi, blur, atau alokasi di fase gambar). Hanya hiasan: tak menyentuh sentuhan maupun semantik.
 */
internal fun Modifier.gemInlay(
    color: Color,
    diameter: Dp,
    seat: GemSeat = GemSeat.CENTER,
    inset: Dp = 0.dp,
    alpha: Float = 1f
): Modifier = drawWithCache {
    val r = diameter.toPx() / 2f
    val center = when (seat) {
        GemSeat.CENTER -> Offset(size.width / 2f, size.height / 2f)
        GemSeat.TOP -> Offset(size.width / 2f, inset.toPx() + r)
        GemSeat.START -> Offset(inset.toPx() + r, size.height / 2f)
    }
    fun vertex(i: Int, radius: Float): Offset {
        val angle = (i + 0.5f) * (2f * Math.PI.toFloat() / GEM_SIDES)
        return Offset(center.x + radius * cos(angle), center.y + radius * sin(angle))
    }
    val facets = List(GEM_SIDES) { i ->
        val path = Path().apply {
            val points = listOf(vertex(i, r), vertex(i + 1, r), vertex(i + 1, r * GEM_TABLE_RATIO), vertex(i, r * GEM_TABLE_RATIO))
            moveTo(points[0].x, points[0].y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
            close()
        }
        // Cahaya dari kiri-atas: segi di sisi itu lebih terang, sisi seberangnya lebih gelap.
        val light = -cos((i + 1) * (2f * Math.PI.toFloat() / GEM_SIDES) - Math.PI.toFloat() / 4f)
        path to if (light >= 0f) lerp(color, Color.White, light * 0.6f) else lerp(color, Color.Black, -light * 0.45f)
    }
    val table = lerp(color, Color.White, 0.22f)
    val bezel = Stroke(width = r * 0.28f)
    val rim = Stroke(width = r * 0.1f)
    val spark = Offset(center.x - r * 0.24f, center.y - r * 0.26f)
    onDrawWithContent {
        drawContent()
        drawCircle(GEM_GOLD, radius = r * 1.1f, center = center, style = bezel, alpha = alpha)
        drawCircle(GEM_GOLD_DARK, radius = r * 1.26f, center = center, style = rim, alpha = alpha)
        facets.forEach { (path, shade) -> drawPath(path, shade, alpha = alpha) }
        drawCircle(table, radius = r * GEM_TABLE_RATIO, center = center, alpha = alpha)
        drawCircle(Color.White, radius = r * 0.14f, center = spark, alpha = alpha * 0.95f)
    }
}
