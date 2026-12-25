package com.audioenhancer.booster

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

private const val CUT_SIDES = 8

/**
 * Batu potong: permukaan kontrol itu sendiri menjadi permata (tanpa dudukan emas atau titik tempelan). Semburat warna tema
 * dari kiri-atas + delapan bidang potong samar, digambar DI BAWAH isi (ikon tetap di atas). Statis, dibangun sekali per ukuran.
 */
internal fun Modifier.gemCut(color: Color, shape: Shape, strength: Float = 1f): Modifier = drawWithCache {
    val clip = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
    val center = Offset(size.width / 2f, size.height / 2f)
    val reach = size.maxDimension
    val step = 2f * Math.PI.toFloat() / CUT_SIDES
    fun edge(i: Int) = Offset(center.x + reach * cos((i + 0.5f) * step), center.y + reach * sin((i + 0.5f) * step))
    val facets = List(CUT_SIDES) { i ->
        val path = Path().apply {
            moveTo(center.x, center.y)
            lineTo(edge(i).x, edge(i).y)
            lineTo(edge(i + 1).x, edge(i + 1).y)
            close()
        }
        // Cahaya dari kiri-atas; selang-seling tipis supaya potongan terbaca hanya bila diperhatikan.
        val light = -cos((i + 1) * step - Math.PI.toFloat() / 4f) + if (i % 2 == 0) 0.35f else -0.35f
        val tone = if (light >= 0f) Color.White else Color.Black
        path to tone.copy(alpha = (kotlin.math.abs(light) * 0.055f * strength).coerceAtMost(1f))
    }
    val body = Brush.linearGradient(
        listOf(color.copy(alpha = (0.30f * strength).coerceAtMost(1f)), color.copy(alpha = (0.08f * strength).coerceAtMost(1f))),
        start = Offset.Zero,
        end = Offset(size.width, size.height)
    )
    onDrawWithContent {
        clipPath(clip) {
            drawRect(body)
            facets.forEach { (path, tone) -> drawPath(path, tone) }
        }
        drawContent()
    }
}

/** Kilau tepi setipis rambut di bibir atas tombol: seperti kaca potong, bukan ornamen. */
internal fun Modifier.gemGlint(alpha: Float = 1f): Modifier = drawWithCache {
    val y = 6.dp.toPx()
    val glint = Brush.horizontalGradient(
        0f to Color.Transparent,
        0.30f to Color.White.copy(alpha = 0.40f * alpha),
        0.70f to Color.Transparent
    )
    val stroke = 1.dp.toPx()
    val start = Offset(14.dp.toPx(), y)
    val end = Offset(size.width - 14.dp.toPx(), y)
    onDrawWithContent {
        drawContent()
        if (end.x > start.x) drawLine(glint, start, end, strokeWidth = stroke)
    }
}
