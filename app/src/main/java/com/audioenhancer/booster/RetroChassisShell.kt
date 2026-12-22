package com.audioenhancer.booster

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp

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
