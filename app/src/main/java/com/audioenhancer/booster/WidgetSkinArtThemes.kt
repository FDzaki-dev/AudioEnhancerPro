package com.audioenhancer.booster

import android.graphics.BlurMaskFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.audioenhancer.booster.WidgetSkinArt.argb
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/* Skin widget pasangan tema app, mengikuti mockup yang di-ACC (satuan desain 360x84). Elemen kanan menempel tepi,
 * elemen tengah bergeser setengahnya dan disembunyikan pada widget sempit. */

internal const val GLOW = 4.5f
internal const val SOFT = 1.7f
internal val TAU = (2 * PI).toFloat()

internal val WidgetSkinArt.Pen.roomy: Boolean get() = w >= WidgetSkinArt.EMBLEM_MIN_W

internal fun WidgetSkinArt.Pen.shifted(x: Float, y: Float = top, block: () -> Unit) {
    c.save()
    c.translate(x, y)
    block()
    c.restore()
}

internal fun WidgetSkinArt.Pen.linear(x1: Float, y1: Float, x2: Float, y2: Float, vararg colors: Int): Paint =
    fill(argb(0xFFFFFF)).apply { shader = LinearGradient(x1, y1, x2, y2, colors, null, Shader.TileMode.CLAMP) }

internal fun WidgetSkinArt.Pen.radial(x: Float, y: Float, r: Float, vararg colors: Int): Paint =
    fill(argb(0xFFFFFF)).apply { shader = RadialGradient(x, y, r, colors, null, Shader.TileMode.CLAMP) }

internal fun Paint.stroked(width: Float): Paint = apply {
    style = Paint.Style.STROKE
    strokeWidth = width
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
}

internal fun Paint.blurred(radius: Float): Paint = apply { maskFilter = BlurMaskFilter(radius, BlurMaskFilter.Blur.NORMAL) }

internal fun circlePath(x: Float, y: Float, r: Float) = Path().apply { addCircle(x, y, r, Path.Direction.CW) }

internal fun WidgetSkinArt.Pen.shadow(path: Path, dy: Float, stroke: Float = 0f) = shifted(1f, dy) {
    val paint = fill(argb(0x000000, .6f)).blurred(SOFT)
    c.drawPath(path, if (stroke > 0f) paint.stroked(stroke) else paint)
}

/** Garis radial dari jari-jari [from] ke [to] pada sudut [angle] (radian). */
internal fun WidgetSkinArt.Pen.ray(x: Float, y: Float, angle: Float, from: Float, to: Float, paint: Paint) =
    c.drawLine(x + from * cos(angle), y + from * sin(angle), x + to * cos(angle), y + to * sin(angle), paint)

internal fun WidgetSkinArt.Pen.polar(x: Float, y: Float, r: Float, angle: Float) = "${x + r * cos(angle)},${y + r * sin(angle)}"

// --- Aurora Cathedral ---

private val GLASS = listOf(0x46E0C0L, 0x8FA0FFL, 0xFF8FC0L, 0xFFD27AL)

private fun WidgetSkinArt.Pen.gold(): Paint =
    linear(120f, 0f, 300f, 84f, argb(0xF6E7B0), argb(0x9C8148), argb(0xE8D08E))

internal fun WidgetSkinArt.Pen.cathedral(on: Boolean, status: String) {
    val outline = Path().apply {
        addRoundRect(RectF(1f, 1f, w - 1f, h - 1f), WidgetSkinArt.CATHEDRAL_RADIUS, WidgetSkinArt.CATHEDRAL_RADIUS, Path.Direction.CW)
    }
    c.drawPath(outline, linear(0f, 0f, 90f, h, argb(0x232856), argb(0x090A1C)))
    c.save()
    c.clipPath(outline)
    var x = 8f
    while (x < w - 4f) {
        c.drawPath(parse("M$x,${h - 1f} L$x,${h - 8f} Q${x + 14f},${h - 21f} ${x + 29f},${h - 8f}"), line(argb(0x8C86C8, .22f), .7f))
        x += 29f
    }
    c.restore()
    c.drawPath(outline, gold().stroked(1.5f))
    if (roomy) shifted(dx / 2f) { windows(on) }
    shifted(0f) {
        val title = gold().apply { textSize = 23f; typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC) }
        c.drawText("Boomly", 20f, 39f, title)
        c.drawLine(21f, 48f, 92f, 48f, gold().stroked(.8f))
        val jewel = parse("M100,43.5 L104.5,48 L100,52.5 L95.5,48 Z")
        c.drawPath(jewel, linear(96f, 44f, 104f, 52f, argb(0xE9ECFF), argb(0x5B4FB0)))
        c.drawPath(jewel, line(argb(0xC9B57A), .9f))
        text(status, 21f, 64f, 10f, argb(if (on) 0x8FEBD3 else 0x8089AE), Typeface.SERIF, spacing = .3f)
    }
    shifted(dx) { roseButton(on) }
}

/** Tiga jendela kaca patri beda tinggi, lentera tak di tengah, dan kilau bintang. */
private fun WidgetSkinArt.Pen.windows(on: Boolean) {
    listOf(Triple(142f, 19f, 27f), Triple(165f, 25f, 8f), Triple(194f, 16f, 36f)).forEachIndexed { i, (x, bw, y0) ->
        fun arch(p: Float) = parse(
            "M${x + p},74 L${x + p},${y0 + bw * .6f} Q${x + p},${y0 + p + 4f} ${x + bw / 2f},${y0 + p} " +
                "Q${x + bw - p},${y0 + p + 4f} ${x + bw - p},${y0 + bw * .6f} L${x + bw - p},74 Z"
        )
        shadow(arch(0f), 2.5f)
        c.drawPath(arch(0f), fill(argb(0x05060F)))
        c.drawPath(arch(0f), gold().stroked(1.4f))
        val rows = ((74f - y0) / 11f).toInt()
        val tall = (63f - y0) / rows
        for (k in 0 until rows) {
            for (side in 0..1) {
                val tone = GLASS[(i + k + side * 2) % GLASS.size]
                val px = x + 3f + side * (bw / 2f - 2.5f)
                val py = y0 + 9f + k * tall + side * 2f
                val rect = RectF(px, py, px + bw / 2f - 3.5f, py + tall)
                c.drawRect(rect, linear(px, py, px + 8f, py + tall, argb(tone, if (on) .95f else .17f), argb(tone, if (on) .45f else .07f)))
                c.drawRect(rect, line(argb(0x05060F), .9f))
            }
        }
        c.drawPath(arch(3f), line(argb(0xFFFFFF, .3f), .6f))
        if (on) c.drawPath(parse("M${x + 3f},75 L${x + bw - 3f},75 L${x + bw - 12f},83 L${x - 6f},83 Z"), fill(argb(GLASS[i], .3f)))
    }
    c.drawLine(224f, 2f, 224f, 22f, line(argb(0x9C8148), .8f))
    if (on) dot(224f, 31f, 11f, fill(argb(0xFFD27A, .65f)).blurred(GLOW))
    val lantern = parse("M224,21 L230,28 L228,38 L220,38 L218,28 Z")
    c.drawPath(lantern, linear(218f, 22f, 230f, 38f, argb(if (on) 0xFFF6D8 else 0x3A3F60), argb(if (on) 0xD9983F else 0x191D38)))
    c.drawPath(lantern, gold().stroked(1f))
    dot(224f, 42f, 1.5f, gold())
    listOf(Triple(235f, 58f, 1.6f), Triple(249f, 20f, 1f), Triple(258f, 66f, 1.2f), Triple(132f, 14f, 1.3f)).forEach { (x, y, r) ->
        val star = "M$x,${y - r * 3} L${x + r * .6f},$y L$x,${y + r * 3} L${x - r * .6f},$y Z " +
            "M${x - r * 3},$y L$x,${y - r * .6f} L${x + r * 3},$y L$x,${y + r * .6f} Z"
        c.drawPath(parse(star), fill(argb(0xFFF4D8, if (on) .85f else .2f)))
    }
}

private fun WidgetSkinArt.Pen.roseButton(on: Boolean) {
    val x = 312f
    val y = 42f
    shadow(circlePath(x, y, 32f), 3f)
    dot(x, y, 32f, fill(argb(0x0A0B1C)))
    dot(x, y, 32f, gold().stroked(2f))
    for (i in 0 until 10) {
        val q = i * TAU / 10f
        val end = q + TAU / 10f
        val petal = parse(
            "M${polar(x, y, 21f, q)} L${polar(x, y, 28f, q)} Q${polar(x, y, 33f, (q + end) / 2f)} ${polar(x, y, 28f, end)} " +
                "L${polar(x, y, 21f, end)} Z"
        )
        c.drawPath(petal, fill(argb(if (on) GLASS[i % GLASS.size] else 0x1C2242)))
        c.drawPath(petal, line(argb(0x05060F), 1.2f))
    }
    dot(x, y, 20f, radial(x - 6f, y - 8f, 28f, argb(0x3C4580), argb(0x10132C)))
    dot(x, y, 20f, gold().stroked(1.4f))
    power(x, y + 1f, argb(if (on) 0xA9FFE6 else 0xAEB6D8))
}

// --- Misty Pine ---

internal fun WidgetSkinArt.Pen.pine(on: Boolean, status: String) {
    val green = if (on) 0x9FE8C2L else 0x4E665BL
    val outline = parse("M14,1 L${w - 1f},1 L${w - 1f},${h - 16f} L${w - 16f},${h - 1f} L1,${h - 1f} L1,14 Z")
    c.drawPath(outline, linear(0f, 0f, 70f, h, argb(0x1F3A30), argb(0x07100D)))
    c.save()
    c.clipPath(outline)
    shifted(dx / 2f) {
        for (k in 0..4) {
            val contour = "M118,${18 + k * 13} C160,${2 + k * 14} 190,${40 + k * 9} 236,${20 + k * 12} " +
                "C282,${k * 15} 300,${8 + k * 15} ${356f - dx / 2f},${26 + k * 11}"
            c.drawPath(parse(contour), line(argb(green, .14f), .6f))
        }
    }
    c.restore()
    c.drawPath(outline, linear(0f, 0f, 0f, h, argb(0xA5C9B7), argb(0x24382F)).stroked(1.5f))
    if (roomy) shifted(dx / 2f) { compass(on, green) }
    shifted(0f) {
        text("BOOMLY", 20f, 37f, 18f, argb(0xE9F7F0), Typeface.create(Typeface.MONOSPACE, Typeface.BOLD), spacing = .17f)
        c.drawPath(parse("M21,45 L74,45 L80,51 L112,51"), line(argb(green), .9f))
        text(status.uppercase(), 21f, 64f, 9f, argb(green), Typeface.MONOSPACE, spacing = .44f)
    }
    shifted(dx) { hexButton(on) }
}

/** Pinus menembus cincin kompas terputus, kunang-kunang, dan deret pucuk di kaki. */
private fun WidgetSkinArt.Pen.compass(on: Boolean, green: Long) {
    val x = 196f
    val y = 40f
    shadow(circlePath(x, y, 27f), 2.5f)
    dot(x, y, 27f, radial(x + 9f, y - 10f, 36f,
        argb(if (on) 0xDFFFEF else 0x22332B), argb(if (on) 0x3F8069 else 0x162620), argb(0x0A1813)))
    c.drawArc(RectF(x - 31f, y - 31f, x + 31f, y + 31f), -22.9f, 311.3f, false, line(argb(green), 1.2f))
    for (i in 0 until 24) {
        val q = i * TAU / 24f
        val signed = if (q > TAU / 2f) q - TAU else q
        if (signed <= -1.3f || signed >= -.4f) ray(x, y, q, 31f, if (i % 6 == 0) 34f else 32.5f, line(argb(green), .8f))
    }
    listOf(listOf(190f, 66f, 62f, 17f), listOf(209f, 65f, 36f, 10f), listOf(178f, 64f, 25f, 8f)).forEach { (px, base, tall, bw) ->
        val tip = base - tall
        val right = (1..4).joinToString(" ") { k -> "L${px + bw * k / 4f},${tip + tall * k / 4.6f} L${px + bw * k / 9f},${tip + tall * k / 4.9f}" }
        val left = (4 downTo 1).joinToString(" ") { k ->
            "L${px - bw * k / 9f},${tip + tall * k / 4.9f} L${px - bw * k / 3.4f},${tip + tall * k / 4.4f}"
        }
        val tree = parse("M$px,$tip $right L$px,${base - 4f} $left Z")
        c.drawPath(tree, fill(argb(0x04100C)))
        c.drawPath(tree, line(argb(green), .7f))
    }
    c.drawOval(RectF(156f, 57f, 244f, 67f), fill(argb(0xD8F5E8, if (on) .55f else .13f)).blurred(GLOW))
    listOf(232f to 22f, 243f to 45f, 228f to 60f, 158f to 20f, 252f to 31f).forEach { (fx, fy) ->
        if (on) dot(fx, fy, 3f, fill(argb(0xF0BC66)).blurred(SOFT))
        dot(fx, fy, 1.2f, fill(argb(if (on) 0xFFE4AC else 0x4C4634)))
    }
    listOf(5f, 8f, 6f, 11f, 9f, 13f, 7f, 10f, 14f, 8f, 11f, 6f).forEachIndexed { i, level ->
        val bx = 238f + i * 3.6f
        val peak = if (on) level else 3f
        c.drawPath(parse("M$bx,74 L${bx + 1.6f},${74f - peak} L${bx + 3.2f},74 Z"), fill(argb(green, .9f)))
    }
}

private fun WidgetSkinArt.Pen.hexButton(on: Boolean) {
    val hex = parse("M300,24 L320,12 L340,24 L340,56 L320,68 L300,56 Z")
    if (on) c.drawPath(hex, fill(argb(0x8CF0BE, .55f)).blurred(GLOW))
    shadow(hex, 4f)
    c.drawPath(hex, linear(302f, 14f, 338f, 68f, argb(if (on) 0xD9FFEC else 0x2B4238), argb(if (on) 0x3F8A69 else 0x0C1612)))
    c.drawPath(hex, line(argb(0xA5C9B7), 1.2f))
    c.drawPath(parse("M304,27 L320,17 L336,27 L336,53 L320,63 L304,53 Z"), line(argb(0xFFFFFF, .35f), .7f))
    power(320f, 41f, argb(if (on) 0x052016 else 0x9DB3A7))
}

// --- Studio Equalizer ---

internal fun WidgetSkinArt.Pen.studio(on: Boolean, status: String) {
    val green = if (on) 0x39FF14L else 0x4C5563L
    val r = WidgetSkinArt.STUDIO_RADIUS
    box(1f, 1f, w - 2f, h - 2f, r, linear(0f, 0f, 0f, h, argb(0x444B58), argb(0x14161C)))
    var y = 5f
    while (y < h - 2f) {
        c.drawLine(3f, y, w - 3f, y, line(argb(0xFFFFFF, .045f), .4f))
        y += 3f
    }
    box(1f, 1f, w - 2f, h - 2f, r, linear(0f, 0f, 0f, h, argb(0xAEB6C4), argb(0x2A2F39)).stroked(1.5f))
    if (roomy) shifted(dx / 2f) { patchBay(on) }
    shifted(0f) {
        val tape = parse("M16,15 L108,12 L105,18 L109,24 L106,30 L109,39 L17,42 L20,35 L16,29 L19,22 Z")
        shadow(tape, 1.5f)
        c.drawPath(tape, fill(argb(0xE6DDC2)))
        c.save()
        c.rotate(-1.8f, 62f, 28f)
        text("Boomly", 25f, 34f, 19f, argb(0x1B1D22), Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC))
        c.restore()
        if (on) dot(23f, 61f, 5f, fill(argb(green)).blurred(SOFT))
        dot(23f, 61f, 3f, fill(argb(green)))
        text(status.uppercase(), 32f, 64f, 9f, argb(if (on) 0x39FF14 else 0x99A1AE), Typeface.MONOSPACE, spacing = .22f)
    }
    shifted(dx) { knobButton(on, green) }
}

/** Patch bay: enam jack, dua kabel menyilang, dan kolom LED. */
private fun WidgetSkinArt.Pen.patchBay(on: Boolean) {
    box(128f, 10f, 138f, 64f, 7f, fill(argb(0x0B0D11)))
    box(128f, 10f, 138f, 64f, 7f, line(argb(0x5B6372), 1f))
    listOf(24f, 60f).forEach { y ->
        listOf(143f, 167f, 191f).forEach { x ->
            dot(x, y, 7f, linear(x - 7f, y - 7f, x + 7f, y + 7f, argb(0xE4E8EF), argb(0x4B515E)))
            dot(x, y, 3.4f, fill(argb(0x050608)))
        }
    }
    cable(143f to 24f, 191f to 60f, "C140,66 166,18", if (on) 0x39FF14 else 0x4C5563, if (on) 0x39FF14 else 0x333945)
    cable(167f to 60f, 191f to 24f, "C150,30 214,58", if (on) 0xFFC233 else 0x4C5563, if (on) 0xFFC233 else 0x333945)
    listOf(5, 8, 6, 10, 7, 4).forEachIndexed { i, level ->
        for (k in 0 until 11) {
            val tone = when {
                !on || k >= level -> 0x1D232BL
                k > 8 -> 0xFF5A36L
                k > 6 -> 0xFFC233L
                else -> 0x39FF14L
            }
            box(209f + i * 9f, 65f - k * 5f, 6f, 3.4f, .6f, fill(argb(tone)))
        }
    }
}

private fun WidgetSkinArt.Pen.cable(from: Pair<Float, Float>, to: Pair<Float, Float>, bend: String, color: Long, tip: Long) {
    val path = parse("M${from.first},${from.second} $bend ${to.first},${to.second}")
    shadow(path, 4f, stroke = 5f)
    c.drawPath(path, line(argb(color), 4f))
    c.drawPath(path, line(argb(0xFFFFFF, .45f), 1f))
    listOf(from, to).forEach { (x, y) ->
        dot(x, y, 5f, linear(x - 5f, y - 5f, x + 5f, y + 5f, argb(0xFFFFFF), argb(0x59606F)))
        dot(x, y, 2f, fill(argb(tip)))
    }
}

private fun WidgetSkinArt.Pen.knobButton(on: Boolean, green: Long) {
    val x = 314f
    val y = 42f
    for (i in 0 until 15) ray(x, y, 2.36f + i * .337f, 30f, 36f, line(argb(if (i < 11) green else 0x343A45), 2.4f))
    shadow(circlePath(x, y, 26f), 5f)
    dot(x, y, 26f, linear(x - 20f, y - 24f, x + 18f, y + 24f, argb(0x8D95A5), argb(0x343A46), argb(0x121419)))
    for (i in 0 until 36) ray(x, y, i * TAU / 36f, 22.5f, 25.5f, line(argb(0x05060A, .55f), 1f))
    dot(x, y, 19f, radial(x - 7f, y - 9f, 27f, argb(0x59616F), argb(0x1C1F27)))
    dot(x, y, 19f, line(argb(0xAEB6C4), .6f))
    power(x, y + 1f, argb(if (on) 0x39FF14 else 0xC0C6D0))
}
