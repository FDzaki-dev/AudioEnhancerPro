package com.audioenhancer.booster

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

/**
 * "Permata" per identitas tema: penanda kecil di pusat thumb yang bahasanya sama dengan motif knob tema (bukan batu seragam).
 * Statis: Path dibangun sekali per ukuran di cache gambar. `null` = titik bulat.
 */
internal fun Modifier.themeGem(motif: DepthKnobMotif?, color: Color): Modifier = drawWithCache {
    val c = Offset(size.width / 2f, size.height / 2f)
    val r = 4.dp.toPx()
    val line = 1.2.dp.toPx()
    val glint = lerp(color, Color.White, 0.65f)
    fun at(x: Float, y: Float) = Offset(c.x + x * r, c.y + y * r)
    fun shape(p: List<Offset>) = Path().apply {
        moveTo(p[0].x, p[0].y)
        for (i in 1 until p.size) lineTo(p[i].x, p[i].y)
        close()
    }
    val path: Path? = when (motif) {
        // Batu kunci lengkung.
        DepthKnobMotif.ARCH -> shape(listOf(at(-0.9f, -0.8f), at(0.9f, -0.8f), at(0.5f, 0.9f), at(-0.5f, 0.9f)))
        // Helai daun.
        DepthKnobMotif.VEIN -> Path().apply {
            moveTo(at(-0.9f, 0.9f).x, at(-0.9f, 0.9f).y)
            quadraticTo(at(-0.9f, -0.9f).x, at(-0.9f, -0.9f).y, at(0.9f, -0.9f).x, at(0.9f, -0.9f).y)
            quadraticTo(at(0.9f, 0.9f).x, at(0.9f, 0.9f).y, at(-0.9f, 0.9f).x, at(-0.9f, 0.9f).y)
            close()
        }
        // Belah ketupat lencana.
        DepthKnobMotif.PLAQUE -> shape(listOf(at(0f, -1.15f), at(0.85f, 0f), at(0f, 1.15f), at(-0.85f, 0f)))
        // Oktagon bezel.
        DepthKnobMotif.BEZEL -> shape(
            listOf(
                at(-0.45f, -1f), at(0.45f, -1f), at(1f, -0.45f), at(1f, 0.45f),
                at(0.45f, 1f), at(-0.45f, 1f), at(-1f, 0.45f), at(-1f, -0.45f)
            )
        )
        else -> null
    }
    val stroke = Stroke(width = line)
    onDrawWithContent {
        drawContent()
        when (motif) {
            // Tiga alur genggam tutup fader.
            DepthKnobMotif.GRIP -> for (i in -1..1) {
                drawLine(if (i == 0) color else glint, at(i * 0.7f, -0.9f), at(i * 0.7f, 0.9f), strokeWidth = line, cap = StrokeCap.Round)
            }
            // Tanda silang bidik HUD.
            DepthKnobMotif.RETICLE, DepthKnobMotif.SONAR -> {
                drawLine(color, at(-1.2f, 0f), at(1.2f, 0f), strokeWidth = line)
                drawLine(color, at(0f, -1.2f), at(0f, 1.2f), strokeWidth = line)
                drawCircle(glint, radius = r * 0.3f, center = c)
            }
            // Planet dengan cincin orbit.
            DepthKnobMotif.ORBIT -> {
                drawCircle(color, radius = r * 0.55f, center = c)
                drawCircle(glint, radius = r * 1.15f, center = c, style = stroke, alpha = 0.6f)
            }
            else -> {
                if (path != null) drawPath(path, color) else drawCircle(color, radius = r, center = c)
                drawCircle(glint, radius = r * 0.22f, center = at(-0.3f, -0.35f))
            }
        }
    }
}
