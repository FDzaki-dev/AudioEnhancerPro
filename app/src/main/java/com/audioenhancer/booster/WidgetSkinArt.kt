package com.audioenhancer.booster

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import kotlin.math.min

/** Menggambar skin non-klasik ke satu bitmap (satuan desain 360x84, mengikuti mockup). Elemen kanan menempel ke tepi kanan,
 *  jadi tak ada yang gepeng saat widget dilebarkan. Digambar hanya saat status/skin/ukuran berubah. */
internal object WidgetSkinArt {
    private const val BASE_W = 360f
    private const val BASE_H = 84f
    private const val MIN_W = 300f
    internal const val EMBLEM_MIN_W = 340f
    private const val MAX_SCALE_PX = 4f
    private const val MIN_CLIP_RADIUS_DP = 28f // radius AOSP; sebagian launcher melaporkan lebih kecil dari yang dipakai
    private const val CORNER_FACTOR = 0.293f // 1 - 1/akar(2): jarak busur sudut ke sudut kotak, per satuan radius
    private const val INSET_SLACK_DP = 0.5f
    private const val TIDE_RADIUS = 24f
    private const val RACING_RADIUS = 14f
    private const val AMBER_RADIUS = 6f
    internal const val CATHEDRAL_RADIUS = 18f
    internal const val PINE_RADIUS = 1f // dua sudutnya siku
    internal const val STUDIO_RADIUS = 11f
    internal const val SERENE_SMALL_RADIUS = 15f // sudut terkecil pelat asimetris
    internal const val DUSK_SMALL_RADIUS = 9f
    internal const val SYNTH_RADIUS = 6f
    internal const val SUBZERO_RADIUS = 3f

    fun draw(context: Context, skin: WidgetSkin, running: Boolean, widthDp: Int, heightDp: Int): Bitmap {
        val density = min(context.resources.displayMetrics.density, MAX_SCALE_PX)
        val wDp = widthDp.coerceIn(120, 500).toFloat()
        val hDp = heightDp.coerceIn(40, 200).toFloat()
        val bitmap = Bitmap.createBitmap((wDp * density).toInt(), (hDp * density).toInt(), Bitmap.Config.ARGB_8888)
        val inset = safeInsetDp(context, skin, min(hDp / BASE_H, wDp / MIN_W))
        val innerW = wDp - 2 * inset
        val innerH = hDp - 2 * inset
        val unit = min(innerH / BASE_H, innerW / MIN_W)
        val c = Canvas(bitmap).apply {
            translate(inset * density, inset * density)
            scale(density * unit, density * unit)
        }
        val pen = Pen(c, innerW / unit, innerH / unit)
        val status = context.getString(if (running) R.string.qs_tile_subtitle_on else R.string.qs_tile_subtitle_off)
        when (skin) {
            WidgetSkin.OBSIDIAN -> pen.tide(context, running)
            WidgetSkin.RACING -> pen.racing(context, running)
            WidgetSkin.AMBER -> pen.amber(context, running)
            WidgetSkin.CATHEDRAL -> pen.cathedral(running, status)
            WidgetSkin.PINE -> pen.pine(running, status)
            WidgetSkin.STUDIO -> pen.studio(running, status)
            WidgetSkin.SERENE -> pen.serene(running, context.getString(if (running) R.string.widget_serene_on else R.string.widget_serene_off))
            WidgetSkin.DUSK -> pen.dusk(running, context.getString(if (running) R.string.widget_dusk_on else R.string.widget_dusk_off))
            WidgetSkin.SYNTH -> pen.synth(context, running)
            WidgetSkin.SUBZERO -> pen.subzero(running, status)
            WidgetSkin.COSMIC -> Unit // memakai layout klasik
        }
        return bitmap
    }

    /** Jarak pelat dari tepi agar sudutnya tak dipangkas sudut bulat launcher (Android 12+). */
    private fun safeInsetDp(context: Context, skin: WidgetSkin, unit: Float): Float {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return 0f
        val res = context.resources
        val systemDp = res.getDimension(android.R.dimen.system_app_widget_background_radius) / res.displayMetrics.density
        val plateDp = plateRadius(skin) * unit
        val overlap = (systemDp.coerceAtLeast(MIN_CLIP_RADIUS_DP) - plateDp).coerceAtLeast(0f)
        return overlap * CORNER_FACTOR + INSET_SLACK_DP
    }

    private fun plateRadius(skin: WidgetSkin): Float = when (skin) {
        WidgetSkin.OBSIDIAN -> TIDE_RADIUS
        WidgetSkin.RACING -> RACING_RADIUS
        WidgetSkin.AMBER -> AMBER_RADIUS
        WidgetSkin.CATHEDRAL -> CATHEDRAL_RADIUS
        WidgetSkin.PINE -> PINE_RADIUS
        WidgetSkin.STUDIO -> STUDIO_RADIUS
        WidgetSkin.SERENE -> SERENE_SMALL_RADIUS
        WidgetSkin.DUSK -> DUSK_SMALL_RADIUS
        WidgetSkin.SYNTH -> SYNTH_RADIUS
        WidgetSkin.SUBZERO -> SUBZERO_RADIUS
        WidgetSkin.COSMIC -> 0f // tak digambar di sini
    }

    internal fun argb(hex: Long, alpha: Float = 1f): Int = ((alpha * 255).toInt() shl 24) or (hex.toInt() and 0xFFFFFF)

    internal class Pen(val c: Canvas, val w: Float, val h: Float) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val top = (h - BASE_H) / 2f
        val dx = w - BASE_W

        fun fill(color: Int) = paint.apply { reset(); isAntiAlias = true; this.color = color }
        fun line(color: Int, width: Float) =
            fill(color).apply { style = Paint.Style.STROKE; strokeWidth = width; strokeCap = Paint.Cap.ROUND }
        fun grad(y: Float, height: Float, a: Long, b: Long) =
            fill(argb(a)).apply { shader = LinearGradient(0f, y, 0f, y + height, argb(a), argb(b), Shader.TileMode.CLAMP) }

        fun box(x: Float, y: Float, bw: Float, bh: Float, r: Float, p: Paint) = c.drawRoundRect(RectF(x, y, x + bw, y + bh), r, r, p)
        fun dot(x: Float, y: Float, r: Float, p: Paint) = c.drawCircle(x, y, r, p)

        fun text(s: String, x: Float, y: Float, size: Float, color: Int, face: Typeface = Typeface.SANS_SERIF,
                         align: Paint.Align = Paint.Align.LEFT, spacing: Float = 0f) =
            c.drawText(s, x, y, fill(color).apply { textSize = size; typeface = face; textAlign = align; letterSpacing = spacing })

        fun power(x: Float, y: Float, color: Int) {
            c.drawLine(x, y - 11f, x, y - 1f, line(color, 2.8f))
            c.drawArc(RectF(x - 10f, y - 9.6f, x + 10f, y + 10.4f), -53f, 286f, false, line(color, 2.8f))
        }

        fun parse(d: String): Path {
            val path = Path()
            Regex("([MLCQZ])([^MLCQZ]*)").findAll(d).forEach { match ->
                val n = match.groupValues[2].split(' ', ',').filter { it.isNotBlank() }.map { it.toFloat() }
                when (match.groupValues[1]) {
                    "M" -> path.moveTo(n[0], n[1])
                    "L" -> n.chunked(2).forEach { path.lineTo(it[0], it[1]) }
                    "C" -> path.cubicTo(n[0], n[1], n[2], n[3], n[4], n[5])
                    "Q" -> path.quadTo(n[0], n[1], n[2], n[3])
                    else -> path.close()
                }
            }
            return path
        }

        private fun emblem(strokes: List<EmblemStroke>, x: Float, y: Float, color: Long, k: Float = 1f) {
            if (w < EMBLEM_MIN_W) return // widget sempit: emblem disembunyikan agar teks lega
            c.save()
            c.translate(x, y)
            c.scale(k, k)
            strokes.forEach { c.drawPath(parse(it.path), if (it.width == 0f) fill(argb(color, it.alpha)) else line(argb(color, it.alpha), it.width)) }
            c.restore()
        }

        fun plate(r: Float, a: Long, b: Long, edge: Long) {
            box(1f, 1f, w - 2f, h - 2f, r, grad(0f, h, a, b))
            box(1f, 1f, w - 2f, h - 2f, r, line(argb(edge), 1.3f))
        }

        fun clipPlate(r: Float) = c.clipPath(Path().apply { addRoundRect(RectF(2f, 2f, w - 2f, h - 2f), r, r, Path.Direction.CW) })

        fun tide(context: Context, on: Boolean) {
            plate(TIDE_RADIUS, 0x1A2536, 0x090E17, 0x33465C)
            c.save()
            clipPlate(TIDE_RADIUS - 1f)
            c.save()
            c.translate(0f, h - BASE_H)
            c.scale(w / BASE_W, 1f)
            val back = if (on) "M0,66 C40,64 62,55 104,59 C146,63 170,70 214,62 C258,54 292,48 360,57" else "M0,73 C70,72 120,75 190,73 C260,71 300,72 360,74"
            val front = if (on) "M0,72 C34,75 76,64 128,69 C180,74 206,78 254,67 C302,56 322,62 360,69" else "M0,78 C90,77 160,80 240,78 C320,76 320,77 360,79"
            c.drawPath(parse("$back L360,84 L0,84 Z"), fill(argb(0x12788F, if (on) .55f else .22f)))
            c.drawPath(parse("$front L360,84 L0,84 Z"), grad(62f, 22f, 0x1BAAC4, 0x07485C).apply { alpha = if (on) 255 else 77 })
            c.drawPath(parse(front), line(argb(if (on) 0x9BEFFA else 0x3D5A70), 1f))
            c.restore()
            c.restore()
            c.translate(0f, top)
            text("Boomly", 24f, 36f, 19f, argb(0xF0F8FF))
            text(context.getString(if (on) R.string.widget_tide_on else R.string.widget_tide_off), 25f, 52f, 9f, argb(if (on) 0x7FE3F1 else 0x8496AA))
            emblem(WidgetEmblems.NAUTILUS, 226f + dx, 30f, if (on) 0x8FEAF7 else 0x3E5266)
            val x = 318f + dx
            if (on) {
                dot(x, 38f, 25f, line(argb(0x7FE3F1, .5f), 1f))
                dot(x, 38f, 31f, line(argb(0x7FE3F1, .22f), 1f))
            }
            dot(x, 38f, 20f, if (on) grad(18f, 40f, 0xD9FBFF, 0x4FCBE0) else fill(argb(0x141F2E)))
            dot(x, 38f, 20f, line(argb(if (on) 0xB9F4FC else 0x4A5F77), 1f))
            power(x, 39f, argb(if (on) 0x052A33 else 0xA9BACD))
        }

        fun racing(context: Context, on: Boolean) {
            plate(RACING_RADIUS, 0x1D5A3E, 0x082818, 0xC9A85C)
            c.save()
            clipPlate(RACING_RADIUS - 1f)
            val stripe = fill(argb(0xEFE6C8, if (on) .95f else .5f))
            c.drawPath(parse("M${272 + dx},0 L${296 + dx},0 L${262 + dx},$h L${238 + dx},$h Z"), stripe)
            c.drawPath(parse("M${303 + dx},0 L${312 + dx},0 L${278 + dx},$h L${269 + dx},$h Z"), stripe)
            c.restore()
            c.translate(0f, top)
            dot(43f, 42f, 29f, fill(argb(0xF3ECD6)))
            dot(43f, 42f, 29f, line(argb(0x0A2015), 1.5f))
            dot(43f, 42f, 24f, line(argb(0x0F3524), 1f))
            power(43f, 43f, argb(if (on) 0xB3261E else 0x4D584F))
            text("Boomly", 86f, 40f, 20f, argb(0xF8F0D8), Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC))
            text(context.getString(if (on) R.string.widget_racing_on else R.string.widget_racing_off), 88f, 59f, 9f,
                argb(if (on) 0xF2D37A else 0x9DAE9F), Typeface.DEFAULT_BOLD, spacing = .25f)
            emblem(WidgetEmblems.WINGED_WHEEL, 206f, 43f, if (on) 0xE6C873 else 0x5F7A66)
            listOf(0x54D66AL, 0x54D66AL, 0xFFC233L, 0xFFC233L, 0xFF4B36L).forEachIndexed { i, lamp ->
                val y = 16f + i * 13f
                dot(336f + dx, y, 5f, fill(argb(0x06140D)))
                dot(336f + dx, y, 5f, line(argb(0xC9A85C), .8f))
                dot(336f + dx, y, 3.2f, fill(argb(if (on) lamp else 0x24372C)))
            }
        }

        fun amber(context: Context, on: Boolean) {
            plate(AMBER_RADIUS, 0x4A433A, 0x1E1A16, 0x6B6257)
            c.translate(0f, top)
            listOf(9f, w - 9f).forEach { x ->
                listOf(9f, 75f).forEach { y ->
                    dot(x, y, 3.5f, grad(y - 3.5f, 7f, 0xD8D0C2, 0x6B6358))
                    c.drawLine(x - 2f, y + 2f, x + 2f, y - 2f, line(argb(0x1C1915), 1.1f))
                }
            }
            val press = if (on) 2f else 0f
            box(17f, 13f, 58f, 58f, 7f, fill(argb(0x0D0B08)))
            box(20f, 15f + press, 52f, 52f - press, 5f, grad(15f, 52f, 0x57504A, 0x2A2622))
            box(20f, 15f + press, 52f, 52f - press, 5f, line(argb(0x8A7F70), 1f))
            power(46f, 43f + press, argb(if (on) 0xFFC744 else 0xC9C1B4))
            dot(64f, 22f + press, 2.8f, fill(argb(if (on) 0xFF5A36 else 0x4A241C)))
            box(86f, 12f, w - 102f, 60f, 5f, fill(argb(0x0A0805)))
            box(86f, 12f, w - 102f, 60f, 5f, line(argb(0x3A332A), 2f))
            box(90f, 16f, w - 110f, 52f, 3f, if (on) grad(16f, 52f, 0x2A1B04, 0x120C02) else fill(argb(0x15110A)))
            val mono = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            text("BOOMLY", 102f, 35f, 15f, argb(if (on) 0xFFD47A else 0xA08C66), mono, spacing = .13f)
            text(context.getString(if (on) R.string.widget_amber_on else R.string.widget_amber_off), 328f + dx, 33f, 10f,
                argb(if (on) 0xFFB000 else 0x8C7A58), mono, Paint.Align.RIGHT, .1f)
            emblem(WidgetEmblems.TAPE_REEL, 222f + dx / 2f, 29f, if (on) 0xFFB000 else 0x6E5A36, .8f)
            val bars = ((w - 144f) / 7.7f).toInt()
            listOf("L" to .75f, "R" to .61f).forEachIndexed { row, (channel, level) ->
                val y = 45f + row * 11f
                text(channel, 102f, y + 7f, 8f, argb(if (on) 0xFFB000 else 0x6E5A36), mono)
                for (i in 0 until bars) {
                    val lit = on && i < bars * level
                    val color = if (lit) { if (i >= bars * .79f) 0xFF5A36L else 0xFFB000L } else 0x33290FL
                    box(114f + i * 7.7f, y, 5.6f, 7f, .8f, fill(argb(color)))
                }
            }
        }
    }
}
