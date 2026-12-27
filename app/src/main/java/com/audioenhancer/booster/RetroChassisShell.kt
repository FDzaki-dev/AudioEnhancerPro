package com.audioenhancer.booster

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.DrawResult
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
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
    val chassis = if (enabled) Modifier.retroHardwareDecor(RetroScreen.preset) else Modifier
    Column(modifier.then(chassis)) {
        Box(Modifier.weight(1f).fillMaxWidth(), content = content)
    }
}

/** Dipanggang per ukuran: pipi kayu, reel kaset, kisi speaker, garis balap, scanline, vignette, 8 sekrup Phillips, kisi ventilasi. Tanpa baca state saat menggambar. */
private fun Modifier.retroHardwareDecor(preset: RetroScreenPreset): Modifier = drawWithCache {
    val scanlineAlpha = preset.scanlineAlpha
    val w = size.width
    val h = size.height
    val unit = 1.dp.toPx()
    val cheek = 11.dp.toPx()
    val woodLeft = Brush.horizontalGradient(listOf(Color(0xFF5A3A26), Color(0xFF2E1C12)), startX = 0f, endX = cheek)
    val woodRight = Brush.horizontalGradient(listOf(Color(0xFF2E1C12), Color(0xFF5A3A26)), startX = w - cheek, endX = w)
    val grain = Path().apply {
        listOf(3f, 7f).forEach { x ->
            listOf(x * unit, w - x * unit).forEach { gx ->
                moveTo(gx, 0f)
                cubicTo(gx + 2f * unit, h * 0.3f, gx - 2f * unit, h * 0.6f, gx + unit, h)
            }
        }
    }
    val reels = listOf(Offset(w * 0.27f, h * 0.30f), Offset(w * 0.73f, h * 0.30f))
    val reelRadius = w * 0.17f
    val spokes = Path().apply {
        reels.forEach { c ->
            for (i in 0 until 6) {
                val a = i * (Math.PI / 3.0)
                val cosA = cos(a).toFloat()
                val sinA = sin(a).toFloat()
                moveTo(c.x + cosA * reelRadius * 0.30f, c.y + sinA * reelRadius * 0.30f)
                lineTo(c.x + cosA * reelRadius * 0.82f, c.y + sinA * reelRadius * 0.82f)
            }
        }
        moveTo(reels[0].x, reels[0].y + reelRadius)
        lineTo(reels[1].x, reels[1].y + reelRadius)
    }
    val grille = Path().apply {
        var gy = h * 0.82f
        while (gy < h - 14f * unit) {
            var gx = cheek + 8f * unit
            while (gx < w - cheek - 8f * unit) {
                addOval(androidx.compose.ui.geometry.Rect(Offset(gx, gy), 1.8f * unit))
                gx += 9f * unit
            }
            gy += 9f * unit
        }
    }
    val bands = listOf(preset.ink2, preset.ink, RETRO_LED).mapIndexed { i, color ->
        val y = h * 0.60f + i * 9f * unit
        Path().apply {
            moveTo(0f, y)
            lineTo(w * 0.55f, y)
            lineTo(w * 0.72f, y - h * 0.07f)
            lineTo(w, y - h * 0.07f)
        } to color.copy(alpha = 0.22f)
    }
    val hairStroke = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2f * unit)
    val bandStroke = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f * unit)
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
        bands.forEach { drawPath(it.first, it.second, style = bandStroke) }
        reels.forEach { c ->
            drawCircle(preset.ink.copy(alpha = 0.14f), reelRadius, c, style = hairStroke)
            drawCircle(preset.ink.copy(alpha = 0.10f), reelRadius * 0.86f, c, style = hairStroke)
            drawCircle(preset.ink2.copy(alpha = 0.18f), reelRadius * 0.24f, c, style = hairStroke)
        }
        drawPath(spokes, preset.ink.copy(alpha = 0.10f), style = hairStroke)
        drawPath(grille, Color(0x99000000))
        drawRect(woodLeft, Offset.Zero, Size(cheek, size.height))
        drawRect(woodRight, Offset(size.width - cheek, 0f), Size(cheek, size.height))
        drawPath(grain, Color(0x55000000), style = hairStroke)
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
private const val SHOWCASE_NEEDLE_LEVEL = 0.72f
private const val WAVE_POINTS = 96
private val RETRO_LED = Color(0xFF85B59B)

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
        RetroScreenPreset.WALNUT -> vuMeter { SHOWCASE_NEEDLE_LEVEL }
        RetroScreenPreset.E_INK -> paperPage(preset)
        RetroScreenPreset.OLED -> singleTrace(preset)
        RetroScreenPreset.SAGE -> oscilloscope(preset)
        RetroScreenPreset.AMBER -> ledBars(preset)
    }
}

/** Primitif 3, meteran jarum analog: [level] 0..1 dibaca di fase GAMBAR, pelat dan skala dipanggang per ukuran. */
private fun CacheDrawScope.vuMeter(level: () -> Float): DrawResult {
    val face = Brush.verticalGradient(listOf(Color(0xFFF0DBB0), Color(0xFFC48F55)))
    val dark = Color(0xFF2A1B10)
    val pivot = Offset(size.width / 2f, size.height * 1.02f)
    val radius = size.height * 0.72f
    fun polar(degrees: Float, length: Float): Offset {
        val rad = degrees * PI.toFloat() / 180f
        return Offset(pivot.x + cos(rad) * length, pivot.y + sin(rad) * length)
    }
    val ticks = Path()
    for (i in 0..8) {
        val angle = 220f + i * 12.5f
        val from = polar(angle, radius)
        val to = polar(angle, radius + 5.dp.toPx())
        ticks.moveTo(from.x, from.y)
        ticks.lineTo(to.x, to.y)
    }
    val arcOrigin = pivot - Offset(radius, radius)
    val arcSize = Size(radius * 2f, radius * 2f)
    val thin = Stroke(1.dp.toPx())
    val zone = Stroke(3.dp.toPx())
    val frame = Stroke(3.dp.toPx())
    val needle = radius + 4.dp.toPx()
    return onDrawBehind {
        val tip = polar(220f + level().coerceIn(0f, 1f) * 100f, needle)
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

/**
 * Dek spektrum tema Retro (pengganti bar): meteran jarum + monitor dua gelombang, digerakkan [levels] yang sama dengan bar lama.
 * Tanpa timer/animasi sendiri: gambar ulang hanya saat data berubah; [levels] dibaca di fase gambar (0 rekomposisi).
 */
@Composable
internal fun RetroSpectrumDeck(levels: () -> FloatArray, modifier: Modifier = Modifier) {
    val preset = RetroScreen.preset
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AnalogNeedleGauge({ signalLevel(levels()) }, Modifier.width(92.dp).fillMaxHeight())
        DualWaveMonitor(preset, levels, Modifier.weight(1f).fillMaxHeight())
    }
}

@Composable
private fun AnalogNeedleGauge(normalizedProvider: () -> Float, modifier: Modifier) {
    Box(modifier.graphicsLayer().clip(RetroWindowShape).drawWithCache { vuMeter(normalizedProvider) })
}

/** Primitif 2, kaca layar cekung: latar, grid kalibrasi, dan bingkai; dipanggang per ukuran/preset. */
private fun Modifier.retroDisplayViewport(preset: RetroScreenPreset): Modifier = drawWithCache {
    val grid = Path()
    for (i in 1 until 8) {
        grid.moveTo(size.width * i / 8f, 0f)
        grid.lineTo(size.width * i / 8f, size.height)
    }
    for (i in 1 until 4) {
        grid.moveTo(0f, size.height * i / 4f)
        grid.lineTo(size.width, size.height * i / 4f)
    }
    val gridColor = preset.ink.copy(alpha = 0.14f)
    val frameColor = preset.ink.copy(alpha = 0.35f)
    val hair = Stroke(1.dp.toPx())
    onDrawBehind {
        drawRect(preset.screenBg)
        drawPath(grid, gridColor, style = hair)
        drawRect(frameColor, style = hair)
    }
}

/** Primitif 4, dua gelombang harmonik: amplitudo mengikuti band spektrum; hening = garis datar. Path dipakai ulang antar frame. */
@Composable
private fun DualWaveMonitor(preset: RetroScreenPreset, levels: () -> FloatArray, modifier: Modifier) {
    Box(
        modifier
            .graphicsLayer()
            .clip(RetroWindowShape)
            .retroDisplayViewport(preset)
            .drawWithCache {
                val primary = Path()
                val secondary = Path()
                val thick = Stroke(1.75.dp.toPx(), cap = StrokeCap.Round)
                val thin = Stroke(1.dp.toPx(), cap = StrokeCap.Round)
                val back = preset.ink2.copy(alpha = 0.85f)
                onDrawBehind {
                    val bands = levels()
                    primary.reset()
                    secondary.reset()
                    val mid = size.height / 2f
                    for (i in 0..WAVE_POINTS) {
                        val t = i / WAVE_POINTS.toFloat()
                        val x = size.width * t
                        val y1 = mid - sin(t * 12f * PI.toFloat()) * mid * 0.86f * bandAt(bands, t)
                        val y2 = mid - cos(t * 7f * PI.toFloat()) * mid * 0.60f * bandAt(bands, 1f - t)
                        if (i == 0) {
                            primary.moveTo(x, y1)
                            secondary.moveTo(x, y2)
                        } else {
                            primary.lineTo(x, y1)
                            secondary.lineTo(x, y2)
                        }
                    }
                    drawPath(secondary, back, style = thin)
                    drawPath(primary, preset.ink, style = thick)
                }
            }
    )
}

/** Level band pada posisi [t] (0..1), diinterpolasi linear antar band. */
private fun bandAt(bands: FloatArray, t: Float): Float {
    if (bands.isEmpty()) return 0f
    val position = t.coerceIn(0f, 1f) * (bands.size - 1)
    val low = position.toInt()
    val high = minOf(low + 1, bands.size - 1)
    return (bands[low] + (bands[high] - bands[low]) * (position - low)).coerceIn(0f, 1f)
}

/** Level jarum: tengah-tengah antara puncak dan rata-rata band. */
private fun signalLevel(bands: FloatArray): Float {
    if (bands.isEmpty()) return 0f
    var peak = 0f
    var sum = 0f
    for (band in bands) {
        val value = band.coerceIn(0f, 1f)
        peak = maxOf(peak, value)
        sum += value
    }
    return (peak + sum / bands.size) / 2f
}

/** Primitif 7, sakelar tuas logam dua posisi: tuas bergeser, LED sage menyala di sisi yang ditinggalkan tuas. Ukuran sama dengan sakelar lain. */
@Composable
internal fun HardwareToggleSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier,
    enabled: Boolean
) {
    val position = animateFloatAsState(if (checked) 1f else 0f, tween(120), label = "retroLever")
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .then(if (onCheckedChange != null) Modifier.minimumInteractiveComponentSize() else Modifier)
            .size(width = 46.dp, height = 26.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .then(
                if (onCheckedChange != null) {
                    Modifier.toggleable(
                        value = checked, enabled = enabled, interactionSource = interaction, indication = null,
                        role = Role.Switch, onValueChange = onCheckedChange
                    )
                } else {
                    Modifier
                }
            )
            .drawWithCache {
                val pad = 3.dp.toPx()
                val lever = Size(20.dp.toPx(), size.height - pad * 2f)
                val travel = size.width - pad * 2f - lever.width
                val corner = CornerRadius(3.dp.toPx())
                val metal = Brush.verticalGradient(listOf(Color(0xFFB4B8B1), Color(0xFF4A4F4C)), startY = pad, endY = pad + lever.height)
                val frame = Stroke(1.dp.toPx())
                val ridge = 1.5.dp.toPx()
                val led = 3.5.dp.toPx()
                val ledInset = pad + 9.dp.toPx()
                onDrawBehind {
                    val p = position.value
                    val on = p > 0.5f
                    drawRoundRect(Color(0xFF0B0D0C), cornerRadius = corner)
                    drawRoundRect(Color(0xFF626661), cornerRadius = corner, style = frame)
                    val lamp = Offset(if (on) ledInset else size.width - ledInset, size.height / 2f)
                    if (on) drawCircle(RETRO_LED.copy(alpha = 0.3f), led * 2f, lamp)
                    drawCircle(if (on) RETRO_LED else Color(0xFF3A3E3B), led, lamp)
                    val left = pad + travel * p
                    drawRoundRect(metal, Offset(left, pad), lever, corner)
                    for (i in -1..1) {
                        val x = left + lever.width / 2f + i * 4.dp.toPx()
                        drawLine(Color(0xFF242725), Offset(x, pad * 2f), Offset(x, size.height - pad * 2f), ridge)
                    }
                }
            }
    )
}
