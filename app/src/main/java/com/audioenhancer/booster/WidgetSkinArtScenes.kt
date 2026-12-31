package com.audioenhancer.booster

import android.content.Context
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.audioenhancer.booster.WidgetSkinArt.argb

/* Skin Serene M3, Cosmic Dusk, Synthwave Noir, Subzero Cartography sesuai mockup yang di-ACC (satuan desain 360x84). */

private fun WidgetSkinArt.Pen.plateShape(tl: Float, tr: Float, br: Float, bl: Float) = Path().apply {
    addRoundRect(RectF(1f, 1f, w - 1f, h - 1f), floatArrayOf(tl, tl, tr, tr, br, br, bl, bl), Path.Direction.CW)
}

private fun WidgetSkinArt.Pen.clipped(path: Path, block: () -> Unit) {
    c.save()
    c.clipPath(path)
    block()
    c.restore()
}

private fun WidgetSkinArt.Pen.oval(x: Float, y: Float, rx: Float, ry: Float, paint: Paint) =
    c.drawOval(RectF(x - rx, y - ry, x + rx, y + ry), paint)

private fun WidgetSkinArt.Pen.sparkle(x: Float, y: Float, r: Float, color: Int) = c.drawPath(
    parse("M$x,${y - r} L${x + r * .27f},$y L$x,${y + r} L${x - r * .27f},$y Z M${x - r},$y L$x,${y - r * .27f} L${x + r},$y L$x,${y + r * .27f} Z"),
    fill(color)
)

// --- Serene M3: taman mekar (aktif) / terlelap (nonaktif) ---

internal fun WidgetSkinArt.Pen.serene(on: Boolean, status: String) {
    val big = 34f
    val small = WidgetSkinArt.SERENE_SMALL_RADIUS
    val outline = plateShape(big, small, big, small)
    c.drawPath(outline, linear(0f, 0f, 90f, h, argb(if (on) 0x3A4A38 else 0x202521), argb(if (on) 0x1A201A else 0x111412)))
    clipped(outline) { if (roomy) shifted(dx / 2f) { garden(on) } }
    c.drawPath(outline, line(argb(if (on) 0x8FA08F else 0x414941), 1.3f))
    shifted(0f) {
        text("Boomly", 22f, 39f, 23f, argb(0xF1F5EE), Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD))
        text(status, 23f, 58f, 9.5f, argb(if (on) 0xCFE6D3 else 0x8D968C), spacing = .05f)
    }
    shifted(dx) { pebbleSwitch(on) }
}

private fun WidgetSkinArt.Pen.leaf(x: Float, y: Float, degrees: Float, length: Float, color: Int) {
    c.save()
    c.translate(x, y)
    c.rotate(degrees)
    val side = length * .45f
    c.drawPath(parse("M0,0 Q$side,${-side} $length,0 Q$side,$side 0,0 Z"), fill(color))
    c.drawLine(1f, 0f, length - 3f, 0f, line(argb(0x14200F, .6f), .5f))
    c.restore()
}

private fun WidgetSkinArt.Pen.blossom(x: Float, y: Float, r: Float) {
    val petal = parse("M0,0 C${-r * .8f},${-r * .5f} ${-r * .6f},${-r * 1.25f} 0,${-r} C${r * .6f},${-r * 1.25f} ${r * .8f},${-r * .5f} 0,0 Z")
    for (i in 0 until 5) {
        c.save()
        c.translate(x, y)
        c.rotate(i * 72f + 12f)
        c.drawPath(petal, linear(0f, -r, 0f, 0f, argb(0xFFF3F6), argb(0xD9A9C4)))
        c.restore()
    }
    dot(x, y, r * .25f, fill(argb(0xF2C36B)))
}

private fun WidgetSkinArt.Pen.garden(on: Boolean) {
    if (on) {
        dot(178f, 64f, 62f, radial(178f, 64f, 62f, argb(0xFFE1B8, .55f), argb(0xFFE1B8, 0f)))
        dot(178f, 40f, 17f, linear(168f, 25f, 188f, 56f, argb(0xFFF1D6), argb(0xF2B98E)))
        listOf(30f, 48f, 68f).forEach { rx -> oval(208f, 73f, rx, rx * .13f, line(argb(0xCFE6D3, .6f - rx * .006f), .8f)) }
    } else {
        dot(178f, 26f, 12f, fill(argb(0xBDB3DA, .25f)).blurred(GLOW))
        c.drawPath(parse("M180,15 C168,17 165,33 178,38 C172,32 171,22 180,15 Z"), fill(argb(0xD5CCEF)))
        listOf(146f to 18f, 160f to 38f, 232f to 14f, 262f to 30f).forEach { (x, y) -> dot(x, y, .9f, fill(argb(0xD5CCEF, .7f))) }
        c.drawPath(parse("M242,22 L248,22 L242,28 L248,28 M253,12 L257,12 L253,16 L257,16"), line(argb(0x8F89A8), 1f))
    }
    listOf(Triple(72f, 28f, 208f), Triple(63f, 19f, 211f)).forEach { (y, rx, cx) ->
        val ry = 6f
        val stone = parse(
            "M${cx - rx},$y C${cx - rx},${y - ry * 1.6f} ${cx + rx},${y - ry * 1.6f} ${cx + rx},$y " +
                "C${cx + rx},${y + ry} ${cx - rx},${y + ry} ${cx - rx},$y Z"
        )
        shadow(stone, 3f)
        c.drawPath(stone, linear(200f, y - ry, 218f, y + ry, argb(if (on) 0xA9B5A3 else 0x4C534B), argb(0x2E362E)))
    }
    val stem = argb(if (on) 0xA9C8AC else 0x56615A)
    val leafTone = argb(if (on) 0x86B08C else 0x414D45)
    if (on) {
        c.drawPath(parse("M209,58 C203,40 214,28 236,18 M208,46 Q196,36 192,26"), line(stem, 1.8f))
        leaf(207f, 46f, -160f, 15f, leafTone)
        leaf(212f, 34f, -10f, 17f, leafTone)
        leaf(193f, 28f, -120f, 11f, leafTone)
        leaf(225f, 23f, 30f, 13f, leafTone)
        blossom(238f, 17f, 10f)
        blossom(192f, 23f, 6.5f)
        blossom(222f, 40f, 4.5f)
        val fallen = argb(0xE5BCD0)
        leaf(250f, 40f, 30f, 6f, fallen)
        leaf(262f, 56f, -40f, 6f, fallen)
        leaf(166f, 62f, 70f, 6f, fallen)
        leaf(244f, 66f, 10f, 6f, fallen)
    } else {
        c.drawPath(parse("M209,58 C205,42 214,33 228,36 Q238,39 238,48"), line(stem, 1.8f))
        leaf(208f, 47f, 150f, 15f, leafTone)
        leaf(218f, 35f, 125f, 12f, leafTone)
        c.drawPath(parse("M238,47 Q233,53 238,60 Q243,53 238,47 Z"), fill(argb(0x7C6675)))
        leaf(238f, 49f, 115f, 6f, leafTone)
        leaf(182f, 74f, 8f, 8f, leafTone)
    }
}

private fun WidgetSkinArt.Pen.pebbleSwitch(on: Boolean) {
    val track = RectF(272f, 23f, 344f, 61f)
    shadow(Path().apply { addRoundRect(track, 19f, 19f, Path.Direction.CW) }, 3f)
    c.drawRoundRect(track, 19f, 19f, linear(0f, 23f, 0f, 61f, argb(if (on) 0x6F9A75 else 0x0D0F0D), argb(if (on) 0xA9C8AC else 0x232823)))
    c.drawRoundRect(track, 19f, 19f, line(argb(if (on) 0xD4EBD7 else 0x6C766C), 1.4f))
    val x = if (on) 325f else 291f
    val r = if (on) 17f else 13f
    shadow(circlePath(x, 42f, r), 3f)
    dot(x, 42f, r, radial(x - 5f, 36f, 24f, argb(if (on) 0xFFFFFF else 0x9AA398), argb(if (on) 0xCFE3CF else 0x596057)))
    power(x, 43f, argb(if (on) 0x1E3A24 else 0x1B1F1B))
    dot(283f, 70f, 1.6f, fill(argb(if (on) 0x56615A else 0xD5CCEF)))
    dot(333f, 70f, 1.6f, fill(argb(if (on) 0xF2C36B else 0x56615A)))
}

// --- Cosmic Dusk: fajar (aktif) / gerhana (nonaktif), tuas kuningan ---

private fun WidgetSkinArt.Pen.brass(): Paint = linear(130f, 0f, 330f, 84f, argb(0xF4D9B0), argb(0x8E6A55))

internal fun WidgetSkinArt.Pen.dusk(on: Boolean, status: String) {
    val small = WidgetSkinArt.DUSK_SMALL_RADIUS
    val outline = plateShape(small, 36f, small, small)
    c.drawPath(outline, linear(0f, 0f, 80f, h, argb(if (on) 0x3A2F62 else 0x141730), argb(if (on) 0x120C22 else 0x06070F)))
    clipped(outline) { if (roomy) shifted(dx / 2f) { orrery(on) } }
    c.drawPath(outline, line(argb(if (on) 0x8F88C8 else 0x383C5E), 1.4f))
    shifted(0f) {
        text("Boomly", 21f, 39f, 22f, argb(if (on) 0xF6F2FF else 0xA9ABC8), Typeface.create(Typeface.SERIF, Typeface.BOLD))
        c.drawLine(23f, 48f, 96f, 48f, brass().stroked(.8f))
        text(status, 22f, 63f, 7.6f, argb(if (on) 0xF2C9A0 else 0x7E82A0), Typeface.SERIF, spacing = .21f)
    }
    shifted(dx) { lever(on) }
}

private fun WidgetSkinArt.Pen.orrery(on: Boolean) {
    val x = 196f
    val y = 42f
    if (on) {
        dot(x, y, 88f, radial(x, y, 88f, argb(0xFFB877, .6f), argb(0xB0568A, .3f), argb(0xB0568A, 0f)))
        for (i in 0 until 16) ray(x, y, i * TAU / 16f, 14f, if (i % 2 == 1) 28f else 39f, line(argb(0xFFD9A8, .65f), .8f))
    }
    listOf(122f to 12f, 134f to 70f, 146f to 26f, 244f to 72f, 256f to 10f, 268f to 56f, 232f to 8f).forEach { (sx, sy) ->
        if (on) sparkle(sx, sy, 3f, argb(0xFFF4DE)) else dot(sx, sy, .7f, fill(argb(0x8589A8, .6f)))
    }
    c.save()
    c.rotate(-13f, x, y)
    listOf(27f to 11f, 44f to 19f, 61f to 28f).forEach { (rx, ry) ->
        val orbit = if (on) brass().stroked(.9f) else line(argb(0x4A4660), .9f).apply { pathEffect = DashPathEffect(floatArrayOf(2f, 3f), 0f) }
        oval(x, y, rx, ry, orbit)
    }
    c.restore()
    if (on) {
        dot(x, y, 16f, fill(argb(0xFFC58A)).blurred(GLOW))
        dot(x, y, 13f, radial(x - 4f, y - 5f, 18f, argb(0xFFFCEC), argb(0xFFC27A), argb(0xD96A6A)))
    } else {
        dot(x, y, 14.5f, line(argb(0xB8ACEB, .55f), .9f))
        dot(x, y, 13f, fill(argb(0x05050C)))
        c.drawArc(RectF(x - 14f, y - 12f, x + 6f, y + 12f), 115f, 130f, false, line(argb(0xC9C2F0, .8f), 1.1f))
    }
    val planets = if (on) {
        listOf(listOf(224f, 34f, 5f) to 0x7FD1C1L, listOf(153f, 55f, 4f) to 0xB8ACEBL, listOf(251f, 30f, 6f) to 0xF2B995L)
    } else {
        listOf(listOf(184f, 47f, 5f) to 0x3E5A58L, listOf(171f, 51f, 4f) to 0x454060L, listOf(158f, 56f, 6f) to 0x5A4744L)
    }
    planets.forEach { (at, tone) ->
        val (px, py, r) = at
        shadow(circlePath(px, py, r), 2f)
        dot(px, py, r, linear(px - r, py - r, px + r, py + r, argb(if (on) 0xFFFFFF else tone), argb(tone), argb(0x1C1836)))
    }
    val (rx, ry) = planets.last().first
    c.save()
    c.rotate(-18f, rx, ry)
    oval(rx, ry, 11f, 3f, line(argb(if (on) 0xF4D9B0 else 0x5A4744), 1.2f))
    c.restore()
    if (on) {
        c.drawLine(262f, 70f, 230f, 62f, linear(262f, 70f, 230f, 62f, argb(0x7FD1C1, 0f), argb(0xCFFFF4)).stroked(2f))
        dot(230f, 62f, 2f, fill(argb(0xFFFFFF)))
    }
}

private fun WidgetSkinArt.Pen.lever(on: Boolean) {
    val plate = Path().apply {
        addRoundRect(RectF(290f, 7f, 346f, 77f), floatArrayOf(8f, 8f, 26f, 26f, 8f, 8f, 8f, 8f), Path.Direction.CW)
    }
    shadow(plate, 4f)
    c.drawPath(plate, linear(290f, 7f, 346f, 77f, argb(0x3B3152), argb(0x17132A)))
    c.drawPath(plate, brass().stroked(1.3f))
    listOf(296f to 13f, 296f to 71f, 340f to 71f).forEach { (x, y) -> dot(x, y, 1.6f, brass()) }
    box(314f, 17f, 8f, 50f, 4f, fill(argb(0x05040A)))
    box(314f, 17f, 8f, 50f, 4f, brass().stroked(.8f))
    val knob = if (on) 24f else 60f
    if (on) dot(318f, knob, 13f, fill(argb(0xFFC58A, .85f)).blurred(GLOW))
    c.drawLine(318f, 42f, 318f, knob, line(argb(0x000000, .5f), 7f))
    c.drawLine(318f, 42f, 318f, knob, brass().stroked(4f))
    dot(318f, 42f, 5f, brass())
    dot(318f, 42f, 5f, line(argb(0x2A2010), .8f))
    shadow(circlePath(318f, knob, 11f), 3f)
    dot(318f, knob, 11f, radial(315f, knob - 4f, 16f, argb(if (on) 0xFFF6E0 else 0x8A86A4), argb(if (on) 0xE39A62 else 0x3A3752)))
    c.save()
    c.translate(318f, knob)
    c.scale(.6f, .6f)
    power(0f, 1f, argb(if (on) 0x3A1E10 else 0xF0EEFF))
    c.restore()
    dot(334f, 26f, 2.2f, fill(argb(if (on) 0xFFC58A else 0x3A3448)))
    dot(334f, 58f, 2.2f, fill(argb(if (on) 0x3A3448 else 0x8F88C8)))
}

// --- Synthwave Noir: tombol arcade, jendela senja, judul neon ---

internal fun WidgetSkinArt.Pen.synth(context: Context, on: Boolean) {
    val pink = if (on) 0xFF5FB4L else 0x6B3A58L
    val cyan = if (on) 0x4FE3F0L else 0x35606AL
    val r = WidgetSkinArt.SYNTH_RADIUS
    val outline = plateShape(r, r, r, r)
    c.drawPath(outline, linear(0f, 0f, 0f, h, argb(0x2A1240), argb(0x0B0514)))
    clipped(outline) {
        listOf(62f, 67f, 74f, 82f).forEach { c.drawLine(2f, top + it, w - 2f, top + it, line(argb(pink, .28f), .6f)) }
        for (i in -7..7) c.drawLine(w / 2f + i * 18f, top + 62f, w / 2f + i * 46f, top + 82f, line(argb(pink, .22f), .6f))
    }
    c.drawPath(outline, linear(0f, 0f, w, 0f, argb(pink), argb(cyan)).stroked(1.5f))
    if (roomy) shifted(dx / 2f) { sunsetWindow(on, cyan) }
    shifted(dx / 2f) {
        listOf(206f to 10f, 230f to 15f, 90f to 70f, 238f to 74f, 84f to 12f).forEach { (x, y) -> sparkle(x, y, 3f, argb(if (on) 0xFFD9F0 else 0x5A4668)) }
    }
    shifted(0f) { arcadeButton(on, pink) }
    val state = context.getString(if (on) R.string.qs_tile_subtitle_on else R.string.qs_tile_subtitle_off).uppercase()
    shifted(dx) { neonTitle(on, state, pink, cyan) }
}

private fun WidgetSkinArt.Pen.sunsetWindow(on: Boolean, cyan: Long) {
    val frame = parse("M96,12 L196,8 L190,70 L90,66 Z")
    shadow(frame, 4f)
    c.drawPath(frame, linear(0f, 8f, 0f, 70f, argb(0x1B0B38), argb(if (on) 0x4A1450 else 0x1E0E28)))
    c.drawArc(RectF(112f, 21f, 174f, 83f), 180f, 180f, true,
        linear(0f, 21f, 0f, 52f, argb(if (on) 0xFFE27A else 0x4A3A3A), argb(if (on) 0xFF3F98 else 0x3A1A38)))
    listOf(36f to 1f, 41f to 1.8f, 46f to 2.6f).forEach { (y, tall) ->
        box(111f, y, 64f, tall, 0f, fill(argb(if (on) 0x321048 else 0x190A24)))
    }
    c.drawPath(parse("M93,52 L192,52 L190,68 L91,65 Z"), fill(argb(0x12061E)))
    listOf(55f to 34f, 59f to 24f, 63f to 14f).forEachIndexed { k, (y, wide) ->
        c.drawLine(143f - wide / 2f, y, 143f + wide / 2f, y, line(argb(if (on) 0xFF9A6A else 0x3A2438, .9f - k * .2f), 1.2f))
    }
    if (on) c.drawPath(frame, line(argb(cyan, .7f), 2f).blurred(GLOW))
    c.drawPath(frame, line(argb(cyan), 1.6f))
    c.drawPath(parse("M172,68 C173,48 178,32 188,19"), line(argb(0x05020A), 3.4f))
    listOf(
        "Q176,9 161,15 Q175,15", "Q184,4 169,3 Q179,9", "Q194,6 210,7 Q197,10", "Q202,13 212,25 Q200,19", "Q179,19 172,33 Q180,24"
    ).forEach { c.drawPath(parse("M188,19 $it 188,19 Z"), fill(argb(0x05020A))) }
    if (w >= 360f) {
        listOf(14, 26, 19, 32).forEachIndexed { i, level ->
            for (k in 0 until 8) {
                val tone = if (on && k * 4 < level) { if (k > 4) 0xFF5FB4L else 0x4FE3F0L } else 0x2C1A3AL
                box(201f + i * 5f, 56f - k * 4f, 3.5f, 2.6f, .5f, fill(argb(tone)))
            }
        }
    }
    box(80f, 31f, 8f, 22f, 2f, fill(argb(0x150A22)))
    box(80f, 31f, 8f, 22f, 2f, line(argb(if (on) 0xFF5FB4 else 0x6B3A58), .8f))
    c.drawLine(84f, 35f, 84f, 49f, line(argb(cyan), 1.6f))
    text("1P", 84f, 63f, 6f, argb(if (on) 0xFF5FB4 else 0x6B3A58), Typeface.MONOSPACE, Paint.Align.CENTER)
}

private fun WidgetSkinArt.Pen.arcadeButton(on: Boolean, pink: Long) {
    val x = 43f
    val y = 42f
    shadow(circlePath(x, y, 31f), 4f)
    dot(x, y, 31f, linear(20f, 14f, 66f, 74f, argb(0x5A5170), argb(0x171022)))
    dot(x, y, 31f, line(argb(0x8E7FA8), 1f))
    dot(x, y, 25f, fill(argb(0x07030C)))
    val lift = if (on) 2.5f else 0f
    dot(x, y + 1f + lift, 22f, fill(argb(if (on) 0x7A1F55 else 0x24142C)))
    dot(x, y - 3f + lift, 22f, radial(x - 7f, y - 12f, 32f,
        argb(if (on) 0xFFB0DA else 0x4A3452), argb(if (on) 0xE0378F else 0x2C1A36), argb(if (on) 0x86195A else 0x1C1024)))
    if (on) dot(x, y, 28f, line(argb(pink), 2.5f).blurred(GLOW))
    power(x, y - 2f + lift, argb(if (on) 0xFFF4FB else 0xB59CC0))
}

private fun WidgetSkinArt.Pen.neonTitle(on: Boolean, state: String, pink: Long, cyan: Long) {
    val face = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
    fun name(paint: Paint) = c.drawText("Boomly", 276f, 42f, paint.apply { textSize = 28f; typeface = face; textAlign = Paint.Align.CENTER })
    if (on) name(line(argb(pink), 4f).blurred(GLOW))
    name(line(argb(pink), 2.6f))
    name(fill(argb(if (on) 0xFFF1FA else 0x1A0E26)))
    val rule = parse("M226,50 L318,50 L326,44 L344,44")
    if (on) c.drawPath(rule, line(argb(cyan), 3f).blurred(GLOW))
    c.drawPath(rule, line(argb(cyan), 1.8f))
    text("${if (on) "▶" else "■"} $state", 278f, 66f, 9f, argb(if (on) 0x4FE3F0 else 0x8B7894), Typeface.MONOSPACE, Paint.Align.CENTER, .33f)
    dot(336f, 16f, 7f, fill(argb(if (on) 0xFFE27A else 0x4A3A4A)))
    dot(340f, 14f, 6.4f, fill(argb(0x23103A)))
    c.drawLine(286f, 13f, 312f, 7f, linear(286f, 13f, 312f, 7f, argb(pink, 0f), argb(pink)).stroked(1.4f))
    listOf(258f to 8f, 346f to 62f).forEach { (x, y) -> sparkle(x, y, 3f, argb(if (on) 0xFFD9F0 else 0x5A4668)) }
}

// --- Subzero Cartography: meja navigasi ---

private fun WidgetSkinArt.Pen.navBrass(): Paint = linear(0f, 10f, 30f, 74f, argb(0xF1D89A), argb(0x7A6030))

internal fun WidgetSkinArt.Pen.subzero(on: Boolean, status: String) {
    val tone = if (on) 0x6FD6DFL else 0x3F5F68L
    val r = WidgetSkinArt.SUBZERO_RADIUS
    val outline = plateShape(r, r, r, r)
    c.drawPath(outline, linear(0f, 0f, 60f, h, argb(0x223540), argb(0x081015)))
    clipped(outline) {
        shifted(dx / 2f) {
            for (k in 1..5) oval(262f + k * 3f, 88f - k * 2f, k * 30f, k * 13f, line(argb(tone, .16f), .6f))
        }
    }
    c.drawPath(outline, linear(0f, 0f, 0f, h, argb(0x7C97A0), argb(0x1E2E36)).stroked(1.5f))
    if (roomy) shifted(dx / 2f) { chartTable(on, tone) }
    shifted(0f) {
        val nameplate = RectF(14f, 14f, 110f, 48f)
        shadow(Path().apply { addRoundRect(nameplate, 3f, 3f, Path.Direction.CW) }, 2f)
        c.drawRoundRect(nameplate, 3f, 3f, navBrass())
        c.drawRoundRect(nameplate, 3f, 3f, line(argb(0x4E3D1C), .8f))
        text("Boomly", 62f, 37f, 19f, argb(0x17242B), Typeface.create(Typeface.SERIF, Typeface.BOLD), Paint.Align.CENTER, .05f)
        listOf(19f to 19f, 105f to 19f, 19f to 43f, 105f to 43f).forEach { (x, y) -> dot(x, y, 1.6f, fill(argb(0x4E3D1C))) }
        text(status.uppercase(), 16f, 66f, 9f, argb(if (on) 0x6FD6DF else 0x84979E), Typeface.MONOSPACE, spacing = .33f)
        text("08°39′S 115°13′E", 16f, 77f, 6.2f, argb(0x8BA6AE), Typeface.MONOSPACE)
    }
    shifted(dx) { porthole(on, tone) }
}

private fun WidgetSkinArt.Pen.chartTable(on: Boolean, tone: Long) {
    val gold = argb(0xD9B86A)
    for (i in 0 until 14) c.drawLine(124f, 10f + i * 5f, 124f + if (i % 4 == 0) 8f else 4f, 10f + i * 5f, line(argb(0x8BA6AE, .7f), .7f))
    val mark = if (on) 52f else 46f
    c.drawPath(parse("M135,$mark L142,${mark - 3.5f} L142,${mark + 3.5f} Z"), fill(argb(0xE0BC6A)))
    text("m", 122f, 82f, 6f, argb(0x6F8991), Typeface.MONOSPACE)
    dot(136f, 22f, 9f, line(gold, .8f))
    c.drawPath(parse("M136,9 L138.5,19.5 L149,22 L138.5,24.5 L136,35 L133.5,24.5 L123,22 L133.5,19.5 Z"), fill(gold))
    dot(136f, 22f, 1.8f, fill(argb(0x0B161C)))
    text("N", 136f, 7.5f, 5.5f, gold, Typeface.SERIF, Paint.Align.CENTER)
    val route = line(argb(tone, .9f), 1f).apply { pathEffect = DashPathEffect(floatArrayOf(2f, 2f), 0f) }
    c.drawPath(parse("M141,72 Q147,58 151,68 Q155,78 160,60"), route)
    c.drawPath(parse("M139,70 L144,75 M144,70 L139,75"), line(argb(0xE0795A), 1.4f))
    radar(on, tone)
    val dividers = parse("M237,16 L224,72 M237,16 L257,66")
    shadow(dividers, 3f, stroke = 3f)
    c.drawPath(dividers, navBrass().stroked(3f))
    c.drawPath(parse("M229,48 Q239,54 248,44"), navBrass().stroked(1.2f))
    dot(237f, 15f, 5f, navBrass())
    dot(237f, 15f, 1.6f, fill(argb(0x2A2010)))
    box(266f, 13f, 6f, 48f, 3f, fill(argb(0x061014)))
    box(266f, 13f, 6f, 48f, 3f, line(argb(0x8BA6AE), .8f))
    box(267.5f, if (on) 28f else 48f, 3f, if (on) 32f else 12f, 1.5f, fill(argb(tone)))
    dot(269f, 66f, 6f, fill(argb(tone)))
    dot(269f, 66f, 6f, line(argb(0x8BA6AE), .8f))
    text("-2°", 269f, 79f, 6f, argb(0x8BA6AE), Typeface.MONOSPACE, Paint.Align.CENTER)
    listOf(Triple(150f, 44f, 1.2f), Triple(153f, 37f, .8f)).forEach { (x, y, size) -> dot(x, y, size, line(argb(tone), .7f)) }
}

private fun WidgetSkinArt.Pen.radar(on: Boolean, tone: Long) {
    val x = 187f
    val y = 42f
    shadow(circlePath(x, y, 35f), 4f)
    dot(x, y, 35f, navBrass())
    dot(x, y, 31f, radial(x, y, 31f, argb(if (on) 0x123E46 else 0x101C22), argb(0x030B0E)))
    listOf(10f, 20f).forEach { dot(x, y, it, line(argb(tone, .55f), .6f)) }
    c.drawLine(x - 31f, y, x + 31f, y, line(argb(tone, .45f), .5f))
    c.drawLine(x, y - 31f, x, y + 31f, line(argb(tone, .45f), .5f))
    if (on) {
        for (i in 0 until 14) {
            val sweep = parse("M$x,$y L${polar(x, y, 30f, -.3f - i * .07f)} L${polar(x, y, 30f, -.37f - i * .07f)} Z")
            c.drawPath(sweep, fill(argb(0x6FD6DF, .55f * (1f - i / 14f))))
        }
        dot(x + 15f, y + 11f, 3.5f, fill(argb(0xFFD27A)).blurred(SOFT))
        dot(x + 15f, y + 11f, 1.8f, fill(argb(0xFFE7B0)))
        dot(x - 13f, y - 9f, 1.3f, fill(argb(0xB8F4F8)))
    }
    c.drawPath(parse("M${x - 22f},${y - 16f} Q$x,${y - 33f} ${x + 22f},${y - 18f}"), line(argb(0xFFFFFF, .18f), 1.6f))
}

private fun WidgetSkinArt.Pen.porthole(on: Boolean, tone: Long) {
    val x = 312f
    val y = 42f
    shadow(circlePath(x, y, 32f), 5f)
    dot(x, y, 32f, linear(x - 25f, y - 28f, x + 22f, y + 28f, argb(0xA8BAC0), argb(0x3B515A), argb(0x121F25)))
    for (i in 0 until 8) {
        val angle = i * TAU / 8f + .39f
        dot(x + 27f * kotlin.math.cos(angle), y + 27f * kotlin.math.sin(angle), 2.2f, navBrass())
    }
    dot(x, y, 22f, fill(argb(0x061014)))
    dot(x, y, 19f, radial(x - 6f, y - 8f, 27f, argb(if (on) 0x7FE6EE else 0x24343C), argb(if (on) 0x0F4A55 else 0x0C161B)))
    c.drawPath(parse("M${x - 13f},${y - 8f} Q${x - 4f},${y - 19f} ${x + 9f},${y - 14f}"), line(argb(0xFFFFFF, .35f), 2f))
    power(x, y + 1f, argb(if (on) 0x02171B else 0xA5BAC0))
    listOf(Triple(351f, 14f, 1.8f), Triple(347f, 22f, 1f), Triple(353f, 70f, 1.4f)).forEach { (bx, by, size) -> dot(bx, by, size, line(argb(tone), .7f)) }
}
