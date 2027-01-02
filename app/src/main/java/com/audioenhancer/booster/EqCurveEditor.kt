package com.audioenhancer.booster

// Batch 133 (Fase 8 A, ROI #6 — "Custom EQ curve editor drag-point", instruksi
// eksplisit user "next" setelah backlog ROI PROJECT_STATE.md ditawarkan). Diferensiator
// vs app EQ generic (kebanyakan cuma slider vertikal polos). PELENGKAP `EqualizerSection`
// (BoosterScreen.kt) yang sudah ada, BUKAN pengganti — slider tetap dipertahankan di
// bawah kurva ini buat adjustment presisi (drag di kurva kurang presisi buat nilai
// eksak, wajar untuk UI drag-point manapun). State TIDAK didup: composable ini murni
// "controlled" — baca `levels` (List<Short> yang sama persis dipakai EqualizerSection,
// termasuk instance SnapshotStateList-nya), tulis lewat `onBandChange` yang dipanggil
// pemanggil PERSIS pola `onValueChange` tiap slider (`levels[band] = level` lalu
// teruskan ke callback asli) — 0 duplikasi source-of-truth, 0 risiko desync
// kurva-vs-slider. 0 perubahan ke `AudioEnhancerService.kt`/`BoosterViewModel.kt`:
// backend get/set-band-level + range + center freq SUDAH lengkap sejak lama (Batch 87),
// fitur ini murni tambahan visual di layer UI.

import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Batch 188: kelipatan snap kurva (mB) = `step` slider band di `EqualizerSection` (Batch 169),
 *  supaya drag kurva tak memicu apply-efek (binder) + tulis prefs per 1 mB — cukup per notch 50 mB. */
private const val EQ_CURVE_STEP_MB = 50

private fun eqLevelToY(level: Short, lvMin: Short, lvMax: Short, topPad: Float, bottomPad: Float, h: Float): Float {
    val range = (lvMax - lvMin).toFloat().coerceAtLeast(1f)
    val fraction = (level - lvMin).toFloat() / range // 0 = min, 1 = max
    val usable = h - topPad - bottomPad
    return (h - bottomPad) - fraction * usable
}

private fun eqYToLevel(y: Float, lvMin: Short, lvMax: Short, topPad: Float, bottomPad: Float, h: Float): Short {
    val usable = (h - topPad - bottomPad).coerceAtLeast(1f)
    val clampedY = y.coerceIn(topPad, h - bottomPad)
    val fraction = 1f - (clampedY - topPad) / usable
    val raw = lvMin + fraction * (lvMax - lvMin)
    val snapped = (raw / EQ_CURVE_STEP_MB).roundToInt() * EQ_CURVE_STEP_MB
    return snapped.coerceIn(lvMin.toInt(), lvMax.toInt()).toShort()
}

/** Batch 289: pusat label teks dijepit supaya seluruh teks (lebar [textWidth]) tetap di dalam kanvas selebar
 *  [canvasWidth]. Label pita pertama/terakhir berpusat di x=0 / x=canvasWidth, jadi tanpa jepit separuhnya keluar
 *  kanvas dan terpotong tepi kartu. Teks lebih lebar dari kanvas = dibiarkan di [center] (tak ada ruang yang benar). */
internal fun clampLabelCenter(center: Float, textWidth: Float, canvasWidth: Float): Float {
    val half = textWidth / 2f
    return if (canvasWidth > textWidth) center.coerceIn(half, canvasWidth - half) else center
}

/** Batch 423: pembungkus stabil frekuensi tengah band (`List` mentah membuat [EqCurveEditor] tak bisa di-skip). */
@Immutable
internal data class EqBandFrequencies(val hz: List<Int>)

/**
 * Kurva EQ drag-point. Titik per band cuma bisa digeser VERTIKAL (gain) — posisi
 * horizontal tetap sesuai urutan band (frekuensi TIDAK bisa diubah user, sama seperti
 * slider di bawahnya; band ini bukan parametric EQ). Interpolasi antar titik pakai
 * cubic Bezier sederhana (titik tengah per segmen) — cukup buat 5 titik, tanpa
 * dependency spline eksternal.
 */
private val HifiGlass = Color(0xFF071214)
private val HifiGrid = Color(0xFF1C3F3D)
private val HifiKnobRim = Color(0xFF8597AF)
private val HifiKnobFace = Color(0xFF2C3649)
private val HifiStripes = listOf(Color(0xFFFFD25E), Color(0xFFFF8A30), Color(0xFFD6442A))

@Composable
internal fun EqCurveEditor(
    bandCount: Int,
    levelMin: Short,
    levelMax: Short,
    frequencies: EqBandFrequencies,
    levels: SnapshotStateList<Short>,
    onBandChange: (Int, Short) -> Unit,
    modifier: Modifier = Modifier
) {
    if (bandCount < 2) return // Kurva butuh minimal 2 titik — guard, bukan skenario nyata (fallback selalu 5 band)

    val haptics = rememberAppHaptics()
    val density = LocalDensity.current
    var draggedBand by remember { mutableIntStateOf(-1) }
    // Batch 188: `pointerInput(bandCount)` TIDAK restart saat `levels` berganti instance (reset /
    // preset di EqualizerSection = `remember(bandCount, resetKey)` → list BARU) — lambda gesture
    // lama membaca list basi → hit-test titik meleset. Baca lewat State terbaru.
    val latestLevels by rememberUpdatedState(levels)
    val latestOnBandChange by rememberUpdatedState(onBandChange)
    val latestMin by rememberUpdatedState(levelMin)
    val latestMax by rememberUpdatedState(levelMax)

    // topPad: clearance titik paling atas (gain max) + label nilai saat drag.
    // bottomPad: ruang label frekuensi di bawah kurva.
    val topPadDp = 26.dp
    val bottomPadDp = 22.dp
    val pointRadiusDp = 7.dp
    val pointRadiusActiveDp = 10.dp

    val mutedColor = LocalSkeuTokens.current.mutedText
    // Batch 529: Hi-Fi 78 = layar kaca gelap + kurva tiga garis retro.
    val hifi = LocalAppThemeStyle.current == AppThemeStyle.STUDIO_EQ
    val accent = if (hifi) HifiStripes[1] else EqualizerAccent
    val accent2 = if (hifi) HifiStripes[0] else EqualizerAccent2
    // Batch 530: sisipan samping supaya titik pita pertama/terakhir tetap di dalam layar kaca.
    val sidePadDp = if (hifi) 16.dp else 0.dp

    // Batch 188: objek gambar di-cache lintas frame (sebelumnya Path/Paint/Brush/List/String
    // dialokasi ulang di SETIAP frame draw selama drag).
    val labelPaint = remember(mutedColor, density) {
        android.graphics.Paint().apply {
            color = mutedColor.copy(alpha = 0.85f).toArgb()
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = with(density) { 10.sp.toPx() }
            isAntiAlias = true
        }
    }
    val valuePaint = remember(accent, density) {
        android.graphics.Paint().apply {
            color = accent.toArgb()
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = with(density) { 11.sp.toPx() }
            isAntiAlias = true
            isFakeBoldText = true
        }
    }
    val freqLabels = remember(frequencies, bandCount) {
        List(bandCount) { i -> formatFreqLabel(frequencies.hz.getOrElse(i) { 0 }) }
    }
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(6f, 6f)) }
    val fillBrush = remember(accent, accent2) {
        Brush.verticalGradient(colors = listOf(accent.copy(alpha = 0.28f), accent2.copy(alpha = 0.04f)))
    }
    val strokeBrush = remember(accent, accent2) { Brush.horizontalGradient(colors = listOf(accent, accent2)) }
    val curveStroke = remember(density) { Stroke(width = with(density) { 2.5.dp.toPx() }) }
    val curvePath = remember { Path() }
    val bezelBrush = remember { Brush.verticalGradient(listOf(Color(0xFFC9D3E6), Color(0xFF5A6A8C), Color(0xFF2A344C))) }
    val fillPath = remember { Path() }
    val ys = remember(bandCount) { FloatArray(bandCount) }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            // Batch 189: layer render sendiri — gerak slider band di bawah kurva tak lagi memicu
            // jalan ulang lambda gambar kurva, dan drag kurva hanya me-rekam ulang layer ini.
            .graphicsLayer()
            .pointerInput(bandCount, sidePadDp) {
                val topPad = topPadDp.toPx()
                val bottomPad = bottomPadDp.toPx()
                val sidePad = sidePadDp.toPx()
                // Batch 137 (instruksi eksplisit user, "preventing touch" — cegah band
                // ke-ubah tanpa sengaja cuma karena jari LEWAT/bergerak di atas kurva).
                // SEBELUM ini: onDragStart pilih band ke-TERDEKAT semata dari posisi-X
                // sentuhan-turun, ABAIKAN seberapa jauh Y-nya dari titik itu — artinya
                // sentuhan DI MANA PUN di sepanjang kanvas 150dp ini (termasuk swipe yang
                // cuma numpang lewat, bukan diniatkan pegang titik) langsung mengubah nilai
                // band ke posisi-Y sentuhan itu. Fix: hit-test radius 2D (x DAN y) di
                // sekitar posisi RENDER titik terdekat; di luar radius: 0 band berubah, 0 haptic.
                val hitRadiusPx = 28.dp.toPx()
                // Batch 477: hit-test SEBELUM mengklaim gestur. `detectDragGestures` lama mengonsumsi setiap geseran walau
                // tak ada titik terpegang -> gulir lembar macet di area kurva. Di luar radius kini 0 event dikonsumsi.
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (down.isConsumed) return@awaitEachGesture // sentuhan yang menghentikan gulir bukan pegangan titik
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    val stepX = (w - 2 * sidePad) / (bandCount - 1).coerceAtLeast(1)
                    val band = ((down.position.x - sidePad) / stepX).roundToInt().coerceIn(0, bandCount - 1)
                    val pointY = eqLevelToY(
                        latestLevels.getOrElse(band) { 0 }, latestMin, latestMax, topPad, bottomPad, h
                    )
                    val dx = down.position.x - sidePad - band * stepX
                    val dy = down.position.y - pointY
                    if (dx * dx + dy * dy > hitRadiusPx * hitRadiusPx) return@awaitEachGesture

                    fun setFromY(y: Float) {
                        val newLevel = eqYToLevel(y, latestMin, latestMax, topPad, bottomPad, h)
                        // Batch 188: lewati kalau tetap di notch yang sama.
                        if (newLevel != latestLevels.getOrElse(band) { 0 }) latestOnBandChange(band, newLevel)
                    }

                    // Ketukan tanpa geser tetap tak mengubah nilai (B137).
                    val start = awaitTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                        ?: return@awaitEachGesture
                    draggedBand = band
                    try {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        setFromY(start.position.y)
                        drag(start.id) { change ->
                            setFromY(change.position.y)
                            change.consume()
                        }
                    } finally {
                        draggedBand = -1
                    }
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val topPad = topPadDp.toPx()
        val bottomPad = bottomPadDp.toPx()
        val sidePad = sidePadDp.toPx()
        val stepX = (w - 2 * sidePad) / (bandCount - 1).coerceAtLeast(1)

        val lv = latestLevels
        for (i in 0 until bandCount) {
            ys[i] = eqLevelToY(lv.getOrElse(i) { 0 }, levelMin, levelMax, topPad, bottomPad, h)
        }
        val zeroY = eqLevelToY(0, levelMin, levelMax, topPad, bottomPad, h)

        if (hifi) {
            drawRoundRect(color = HifiGlass, cornerRadius = CornerRadius(14.dp.toPx()))
            for (line in 1..4) {
                val y = h * line / 5f
                drawLine(HifiGrid, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
            }
        }

        // Garis baseline 0 gain, putus-putus
        drawLine(
            color = mutedColor.copy(alpha = 0.35f),
            start = Offset(0f, zeroY),
            end = Offset(w, zeroY),
            strokeWidth = 1.dp.toPx(),
            pathEffect = dashEffect
        )

        // Kurva smooth lewat titik-titik (cubic bezier titik-tengah per segmen)
        curvePath.reset()
        curvePath.moveTo(0f, ys[0])
        curvePath.lineTo(sidePad, ys[0])
        for (i in 1 until bandCount) {
            val midX = sidePad + ((i - 1) * stepX + i * stepX) / 2f
            curvePath.cubicTo(midX, ys[i - 1], midX, ys[i], sidePad + i * stepX, ys[i])
        }
        if (hifi) curvePath.lineTo(w, ys[bandCount - 1])

        // Area fill tipis dari kurva ke garis 0 gain (nuansa "spectrum EQ" asli)
        fillPath.reset()
        fillPath.addPath(curvePath)
        fillPath.lineTo((bandCount - 1) * stepX, zeroY)
        fillPath.lineTo(0f, zeroY)
        fillPath.close()
        if (hifi) {
            // Garis tengah (jingga) tepat melewati titik pita; dua lainnya mengapit.
            HifiStripes.forEachIndexed { index, color ->
                translate(top = (index - 1) * 4.dp.toPx()) {
                    drawPath(path = curvePath, color = color, style = Stroke(width = 4.dp.toPx()))
                }
            }
            // B531: bingkai logam, digambar di atas ujung kurva dan di bawah titik pita.
            val bezel = 2.dp.toPx()
            drawRoundRect(
                brush = bezelBrush,
                topLeft = Offset(bezel / 2f, bezel / 2f),
                size = Size(w - bezel, h - bezel),
                cornerRadius = CornerRadius(14.dp.toPx()),
                style = Stroke(width = bezel)
            )
        } else {
            drawPath(path = fillPath, brush = fillBrush, style = Fill)
            drawPath(path = curvePath, brush = strokeBrush, style = curveStroke)
        }

        for (i in 0 until bandCount) {
            val p = Offset(sidePad + i * stepX, ys[i])
            val isActive = i == draggedBand
            val radius = if (isActive) pointRadiusActiveDp.toPx() else pointRadiusDp.toPx()
            if (hifi) {
                drawCircle(color = HifiKnobRim, radius = radius + 2.dp.toPx(), center = p)
                drawCircle(color = HifiKnobFace, radius = radius, center = p)
                drawCircle(color = HifiStripes[1], radius = radius * 0.4f, center = p)
            } else {
                drawCircle(color = Color.White, radius = radius + 1.dp.toPx(), center = p)
                drawCircle(color = if (isActive) accent else accent2, radius = radius, center = p)
            }

            // Batch 289: pusat label dijepit ke [setengah lebar teks, w - setengah lebar teks]. Sebelumnya label pita
            // pertama/terakhir dipusatkan di titik x=0 / x=w sehingga separuhnya keluar kanvas dan terpotong tepi kartu
            // ("60 Hz" -> "0 Hz", "14 kHz" -> "14 kH:"). Titik & kurva TIDAK bergeser, hanya letak teks.
            val labelX = clampLabelCenter(p.x, labelPaint.measureText(freqLabels[i]), w)
            drawContext.canvas.nativeCanvas.drawText(freqLabels[i], labelX, h - (if (hifi) 8.dp else 4.dp).toPx(), labelPaint)
            if (isActive) {
                val mb = lv.getOrElse(i) { 0 }
                val sign = if (mb > 0) "+" else ""
                val valueText = "$sign$mb mB"
                drawContext.canvas.nativeCanvas.drawText(
                    valueText,
                    clampLabelCenter(p.x, valuePaint.measureText(valueText), w),
                    (p.y - radius - 10.dp.toPx()).coerceAtLeast(12.dp.toPx()),
                    valuePaint
                )
            }
        }
    }
}
