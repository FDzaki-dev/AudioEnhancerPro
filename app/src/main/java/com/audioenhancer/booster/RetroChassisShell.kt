package com.audioenhancer.booster

import android.content.Context
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.DrawResult
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** 5 profil layar. Nama enum = nilai tersimpan. */
internal enum class RetroScreenPreset(
    val label: String, val screenBg: Color, val ink: Color, val ink2: Color, val scanlineAlpha: Float
) {
    WALNUT("Walnut", Color(0xFF1C1613), Color(0xFFE6D5C3), Color(0xFFD98A54), 0.04f),
    E_INK("E-Ink", Color(0xFF1D1D1B), Color(0xFFD2CEC2), Color(0xFFB8705C), 0.03f),
    OLED("OLED", Color(0xFF0C0E10), Color(0xFFCFD8DC), Color(0xFF76B5C5), 0.03f),
    SAGE("Sage", Color(0xFF0F1512), Color(0xFF8FB89E), Color(0xFFE09F5A), 0.20f),
    AMBER("Amber", Color(0xFF16110C), Color(0xFFDCA268), Color(0xFF85B59B), 0.20f);

    val colors = RetroColors.copy(primary = ink, secondary = ink2, background = screenBg, onBackground = ink)
    val brush: Brush = Brush.verticalGradient(listOf(screenBg, screenBg))
}

internal object RetroScreen {
    var preset by mutableStateOf(RetroScreenPreset.WALNUT)
        private set

    fun load(context: Context) {
        val saved = PrefsHelper.getRetroPreset(context)
        preset = RetroScreenPreset.values().firstOrNull { it.name == saved } ?: RetroScreenPreset.WALNUT
    }

    fun select(context: Context, value: RetroScreenPreset) {
        preset = value
        PrefsHelper.setRetroPreset(context, value.name)
    }
}

/** Sasis: hiasan perangkat keras (pemilihan preset ada di hub Tampilan). Tema lain ([enabled] = false) hanya Box biasa. */
@Composable
internal fun RetroChassisShell(enabled: Boolean, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val chassis = if (enabled) Modifier.retroHardwareDecor(RetroScreen.preset.scanlineAlpha) else Modifier
    Column(modifier.then(chassis)) {
        Box(Modifier.weight(1f).fillMaxWidth(), content = content)
    }
}

/** Dipanggang per ukuran: scanline, garis sikat, vignette, 8 sekrup Phillips, kisi ventilasi. Tanpa baca state saat menggambar. */
private fun Modifier.retroHardwareDecor(scanlineAlpha: Float): Modifier = drawWithCache {
    val step = 3.dp.toPx()
    val hair = 1.dp.toPx()
    val edge = 7.dp.toPx()
    val scan = Color.Black.copy(alpha = scanlineAlpha)
    val vignette = Brush.radialGradient(
        listOf(Color.Transparent, Color(0x66000000)), center = Offset(size.width / 2f, size.height / 2f), radius = size.maxDimension * 0.7f
    )
    val xs = listOf(edge, size.width - edge)
    val ys = listOf(edge, size.height * 0.34f, size.height * 0.66f, size.height - edge)
    onDrawBehind {
        var y = 0f
        while (y < size.height) {
            drawRect(scan, Offset(0f, y), Size(size.width, hair))
            drawRect(Color(0x05FFFFFF), Offset(0f, y + hair), Size(size.width, hair / 2f))
            y += step
        }
        drawRect(vignette)
        xs.forEach { x -> ys.forEach { sy -> screw(Offset(x, sy), 4.dp.toPx()) } }
        for (i in -3..3) {
            val vy = size.height / 2f + i * 5.dp.toPx()
            drawRect(Color(0xB8000000), Offset(hair, vy), Size(8.dp.toPx(), 2.dp.toPx()))
            drawRect(Color(0xB8000000), Offset(size.width - 8.dp.toPx() - hair, vy), Size(8.dp.toPx(), 2.dp.toPx()))
        }
    }
}

private fun DrawScope.screw(center: Offset, radius: Float) {
    val slot = radius * 0.6f
    drawCircle(Color(0xFF626661), radius, center)
    drawCircle(Color(0xFF202322), radius * 0.78f, center)
    drawLine(Color(0xFF90948E), center - Offset(slot, 0f), center + Offset(slot, 0f), radius * 0.22f)
    drawLine(Color(0xFF90948E), center - Offset(0f, slot), center + Offset(0f, slot), radius * 0.22f)
}

private val RetroTileShape = RoundedCornerShape(10.dp)
private val RetroWindowShape = RoundedCornerShape(6.dp)

/**
 * Etalase satu preset: ubin = cuplikan layarnya sendiri (material latar + huruf + jendela instrumen khas), bukan ubin generik.
 * Walnut = serat kayu + meteran VU; E-Ink = raster tinta + halaman kertas; OLED = asap + satu garis menyala;
 * Sage = fosfor + osiloskop; Amber = fosfor + bar LED. Semua hiasan statis, dipanggang per ukuran.
 */
@Composable
internal fun RetroPresetCard(
    preset: RetroScreenPreset,
    selected: Boolean,
    description: String,
    selectedLabel: String,
    onSelect: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val base = MaterialTheme.typography.titleMedium
    val titleStyle = remember(preset, selected, base) { retroTitleStyle(preset, selected, base) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val scale = if (pressed) 0.98f else 1f
                scaleX = scale
                scaleY = scale
            }
            .clip(RetroTileShape)
            .retroTileSurface(preset)
            .border(if (selected) 2.dp else 1.dp, preset.ink.copy(alpha = if (selected) 1f else 0.22f), RetroTileShape)
            .selectable(
                selected = selected, interactionSource = interaction, indication = null,
                role = Role.RadioButton, onClick = onSelect
            )
            .heightIn(min = 84.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(preset.label, style = titleStyle, color = preset.ink)
            Text(description, style = MaterialTheme.typography.bodySmall, color = preset.ink.copy(alpha = 0.8f))
        }
        Box(Modifier.size(width = 92.dp, height = 56.dp).clip(RetroWindowShape).retroInstrument(preset))
        Box(Modifier.size(20.dp)) {
            if (selected) Icon(Icons.Filled.Done, contentDescription = selectedLabel, tint = preset.ink, modifier = Modifier.size(20.dp))
        }
    }
}

private fun retroTitleStyle(preset: RetroScreenPreset, selected: Boolean, base: TextStyle): TextStyle {
    val weight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
    return when (preset) {
        RetroScreenPreset.WALNUT -> base.copy(fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontWeight = weight)
        RetroScreenPreset.E_INK -> base.copy(fontFamily = FontFamily.Serif, fontWeight = weight)
        RetroScreenPreset.OLED -> base.copy(
            fontFamily = FontFamily.SansSerif, letterSpacing = 3.sp,
            fontWeight = if (selected) FontWeight.Normal else FontWeight.Light
        )
        RetroScreenPreset.SAGE -> base.copy(fontFamily = FontFamily.Monospace, fontWeight = weight)
        RetroScreenPreset.AMBER -> base.copy(fontFamily = FontFamily.Monospace, letterSpacing = 2.sp, fontWeight = weight)
    }
}

/** Material latar ubin. */
private fun Modifier.retroTileSurface(preset: RetroScreenPreset): Modifier = drawWithCache {
    when (preset) {
        RetroScreenPreset.WALNUT -> woodSurface(preset)
        RetroScreenPreset.E_INK -> halftoneSurface(preset)
        RetroScreenPreset.OLED -> smokeSurface(preset)
        RetroScreenPreset.SAGE, RetroScreenPreset.AMBER -> phosphorSurface(preset)
    }
}

private fun CacheDrawScope.woodSurface(preset: RetroScreenPreset): DrawResult {
    val grain = Path()
    val gap = 7.dp.toPx()
    val wave = 4.dp.toPx()
    var y = gap / 2f
    var row = 0
    while (y < size.height) {
        val lift = if (row % 3 == 0) wave else -wave / 2f
        grain.moveTo(0f, y)
        grain.cubicTo(size.width * 0.3f, y - lift, size.width * 0.6f, y + lift, size.width, y - lift / 2f)
        y += gap
        row++
    }
    val stroke = Stroke(1.5.dp.toPx())
    return onDrawBehind {
        drawRect(preset.screenBg)
        drawPath(grain, Color(0x668A5A36), style = stroke)
    }
}

private fun CacheDrawScope.halftoneSurface(preset: RetroScreenPreset): DrawResult {
    val dots = Path()
    val pitch = 6.dp.toPx()
    val maxRadius = 1.6.dp.toPx()
    var x = pitch / 2f
    while (x < size.width) {
        val radius = maxRadius * (x / size.width)
        var y = pitch / 2f
        while (y < size.height) {
            dots.addOval(Rect(Offset(x, y), radius))
            y += pitch
        }
        x += pitch
    }
    val dotColor = preset.ink.copy(alpha = 0.14f)
    return onDrawBehind {
        drawRect(preset.screenBg)
        drawPath(dots, dotColor)
    }
}

private fun CacheDrawScope.smokeSurface(preset: RetroScreenPreset): DrawResult {
    val high = Brush.radialGradient(
        listOf(preset.ink.copy(alpha = 0.13f), Color.Transparent),
        center = Offset(size.width * 0.72f, 0f), radius = size.width * 0.42f
    )
    val low = Brush.radialGradient(
        listOf(preset.ink2.copy(alpha = 0.10f), Color.Transparent),
        center = Offset(size.width * 0.18f, size.height), radius = size.width * 0.36f
    )
    return onDrawBehind {
        drawRect(preset.screenBg)
        drawRect(high)
        drawRect(low)
    }
}

private fun CacheDrawScope.phosphorSurface(preset: RetroScreenPreset): DrawResult {
    val lines = Path()
    val step = 4.dp.toPx()
    var y = 0f
    while (y < size.height) {
        lines.addRect(Rect(Offset(0f, y), Size(size.width, 1.dp.toPx())))
        y += step
    }
    val glow = Brush.radialGradient(
        listOf(preset.ink.copy(alpha = 0.14f), Color.Transparent),
        center = Offset(size.width / 2f, size.height / 2f), radius = size.width * 0.55f
    )
    val scan = preset.ink.copy(alpha = 0.09f)
    return onDrawBehind {
        drawRect(preset.screenBg)
        drawRect(glow)
        drawPath(lines, scan)
    }
}

/** Jendela instrumen khas tiap preset. */
private fun Modifier.retroInstrument(preset: RetroScreenPreset): Modifier = drawWithCache {
    when (preset) {
        RetroScreenPreset.WALNUT -> vuMeter()
        RetroScreenPreset.E_INK -> paperPage(preset)
        RetroScreenPreset.OLED -> singleTrace(preset)
        RetroScreenPreset.SAGE -> oscilloscope(preset)
        RetroScreenPreset.AMBER -> ledBars(preset)
    }
}

private fun CacheDrawScope.vuMeter(): DrawResult {
    val face = Brush.verticalGradient(listOf(Color(0xFFF0DBB0), Color(0xFFC48F55)))
    val dark = Color(0xFF2A1B10)
    val pivot = Offset(size.width / 2f, size.height * 1.02f)
    val radius = size.height * 0.72f
    fun polar(degrees: Float, length: Float): Offset {
        val rad = degrees * PI.toFloat() / 180f
        return Offset(pivot.x + cos(rad) * length, pivot.y + sin(rad) * length)
    }
    val ticks = Path()
    var angle = 220f
    while (angle <= 320f) {
        val from = polar(angle, radius)
        val to = polar(angle, radius + 5.dp.toPx())
        ticks.moveTo(from.x, from.y)
        ticks.lineTo(to.x, to.y)
        angle += 12.5f
    }
    val arcOrigin = pivot - Offset(radius, radius)
    val arcSize = Size(radius * 2f, radius * 2f)
    val thin = Stroke(1.dp.toPx())
    val zone = Stroke(3.dp.toPx())
    val frame = Stroke(3.dp.toPx())
    val tip = polar(292f, radius + 4.dp.toPx())
    return onDrawBehind {
        drawRect(face)
        drawArc(dark, 220f, 70f, false, arcOrigin, arcSize, style = thin)
        drawArc(Color(0xFFB23A2C), 290f, 30f, false, arcOrigin, arcSize, style = zone)
        drawPath(ticks, dark, style = thin)
        drawLine(dark, pivot, tip, 1.5.dp.toPx(), StrokeCap.Round)
        drawCircle(dark, 6.dp.toPx(), pivot)
        drawRect(Color(0xFF6B4226), style = frame)
    }
}

private fun CacheDrawScope.paperPage(preset: RetroScreenPreset): DrawResult {
    val w = size.width
    val h = size.height
    val ink = preset.screenBg
    val text = Path()
    text.addRect(Rect(w * 0.08f, h * 0.12f, w * 0.60f, h * 0.24f))
    text.addRect(Rect(w * 0.08f, h * 0.36f, w * 0.34f, h * 0.70f))
    val rows = floatArrayOf(0.38f, 0.50f, 0.62f)
    val ends = floatArrayOf(0.90f, 0.82f, 0.88f)
    for (i in rows.indices) text.addRect(Rect(w * 0.40f, h * rows[i], w * ends[i], h * (rows[i] + 0.05f)))
    text.addRect(Rect(w * 0.08f, h * 0.78f, w * 0.86f, h * 0.83f))
    val ribbon = Path().apply {
        moveTo(w * 0.72f, 0f)
        lineTo(w * 0.84f, 0f)
        lineTo(w * 0.84f, h * 0.32f)
        lineTo(w * 0.78f, h * 0.24f)
        lineTo(w * 0.72f, h * 0.32f)
        close()
    }
    return onDrawBehind {
        drawRect(preset.ink)
        drawPath(text, ink)
        drawPath(ribbon, preset.ink2)
    }
}

private fun CacheDrawScope.singleTrace(preset: RetroScreenPreset): DrawResult {
    val w = size.width
    val mid = size.height / 2f
    val h = size.height
    val trace = Path().apply {
        moveTo(w * 0.06f, mid)
        lineTo(w * 0.30f, mid)
        lineTo(w * 0.37f, h * 0.30f)
        lineTo(w * 0.45f, h * 0.82f)
        lineTo(w * 0.53f, h * 0.14f)
        lineTo(w * 0.61f, h * 0.66f)
        lineTo(w * 0.68f, mid)
        lineTo(w * 0.88f, mid)
    }
    val stroke = Stroke(1.25.dp.toPx(), cap = StrokeCap.Round)
    return onDrawBehind {
        drawRect(Color.Black)
        drawPath(trace, preset.ink2, style = stroke)
        drawCircle(preset.ink2.copy(alpha = 0.25f), 6.dp.toPx(), Offset(w * 0.88f, mid))
        drawCircle(Color.White, 2.dp.toPx(), Offset(w * 0.88f, mid))
    }
}

private fun CacheDrawScope.oscilloscope(preset: RetroScreenPreset): DrawResult {
    val w = size.width
    val h = size.height
    val grid = Path()
    for (i in 1 until 6) {
        grid.moveTo(w * i / 6f, 0f)
        grid.lineTo(w * i / 6f, h)
    }
    for (i in 1 until 4) {
        grid.moveTo(0f, h * i / 4f)
        grid.lineTo(w, h * i / 4f)
    }
    val wave = Path()
    for (i in 0..48) {
        val t = i / 48f
        val x = w * t
        val y = h / 2f - sin(t * 4f * PI.toFloat()) * h * 0.30f
        if (i == 0) wave.moveTo(x, y) else wave.lineTo(x, y)
    }
    val gridColor = preset.ink.copy(alpha = 0.22f)
    val glowColor = preset.ink.copy(alpha = 0.25f)
    val hair = Stroke(1.dp.toPx())
    val glow = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
    val core = Stroke(1.75.dp.toPx(), cap = StrokeCap.Round)
    return onDrawBehind {
        drawRect(Color(0xFF06100A))
        drawPath(grid, gridColor, style = hair)
        drawPath(wave, glowColor, style = glow)
        drawPath(wave, preset.ink, style = core)
        drawRect(gridColor, style = hair)
    }
}

private fun CacheDrawScope.ledBars(preset: RetroScreenPreset): DrawResult {
    val levels = intArrayOf(3, 5, 7, 4, 6, 5, 3, 4, 2)
    val segments = 7
    val pad = 6.dp.toPx()
    val gap = 2.dp.toPx()
    val barWidth = (size.width - pad * 2f - gap * (levels.size - 1)) / levels.size
    val segmentHeight = (size.height - pad * 2f - gap * (segments - 1)) / segments
    val lit = Path()
    val peak = Path()
    val unlit = Path()
    for (column in levels.indices) {
        for (segment in 0 until segments) {
            val left = pad + column * (barWidth + gap)
            val top = size.height - pad - (segment + 1) * segmentHeight - segment * gap
            val target = when {
                segment >= levels[column] -> unlit
                segment == levels[column] - 1 -> peak
                else -> lit
            }
            target.addRect(Rect(Offset(left, top), Size(barWidth, segmentHeight)))
        }
    }
    val off = preset.ink.copy(alpha = 0.14f)
    val border = preset.ink.copy(alpha = 0.35f)
    val hair = Stroke(1.dp.toPx())
    return onDrawBehind {
        drawRect(Color(0xFF120B05))
        drawPath(unlit, off)
        drawPath(lit, preset.ink)
        drawPath(peak, preset.ink2)
        drawRect(border, style = hair)
    }
}
