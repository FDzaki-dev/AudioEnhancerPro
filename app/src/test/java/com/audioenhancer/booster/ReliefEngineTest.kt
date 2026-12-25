package com.audioenhancer.booster

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Batch 366: penjaga Modular 3D Relief Engine (Fase 1) — matematika tangga luminansi murni + aturan teks-sumber (tanpa blur). */
class ReliefEngineTest {

    private val source: String = run {
        val rel = "src/main/java/com/audioenhancer/booster/ReliefEngine.kt"
        checkNotNull(listOf(rel, "app/$rel").map { File(it) }.firstOrNull { it.isFile }?.readText()) { "ReliefEngine.kt tidak ditemukan" }
    }

    private fun lightnessOf(hex: Int): Float {
        val hsl = reliefRgbToHsl(((hex shr 16) and 0xFF) / 255f, ((hex shr 8) and 0xFF) / 255f, (hex and 0xFF) / 255f)
        return hsl.lightness
    }

    @Test
    fun `tangga tiga tingkat selalu selisih minimal 4 persen dan berada di rentang spesifikasi`() {
        var l = 0f
        while (l <= 1f) {
            val s = reliefSteps(l)
            assertTrue("kanvas-cekung @$l", s.canvas - s.recessed >= ReliefLadder.MIN_STEP - 1e-4f)
            assertTrue("timbul-kanvas @$l", s.raised - s.canvas >= ReliefLadder.MIN_STEP - 1e-4f)
            assertTrue(s.recessed in 0.04f..0.06f)
            assertTrue(s.canvas in 0.09f..0.12f)
            assertTrue(s.raised in 0.14f..0.18f)
            l += 0.005f
        }
    }

    @Test
    fun `nilai bawaan netral spesifikasi memenuhi aturan selisih 4 persen`() {
        val recessed = lightnessOf(0x0C0E12)
        val canvas = lightnessOf(0x14171F)
        val raised = lightnessOf(0x1D222D)
        assertTrue(canvas - recessed >= ReliefLadder.MIN_STEP)
        assertTrue(raised - canvas >= ReliefLadder.MIN_STEP)
    }

    @Test
    fun `konversi RGB ke HSL dan kembali setia`() {
        val samples = listOf(0x3B82F6, 0xB4455A, 0x8FA58E, 0xFF8A2B, 0x39FF14, 0x14171F, 0x808080)
        for (hex in samples) {
            val r = ((hex shr 16) and 0xFF) / 255f
            val g = ((hex shr 8) and 0xFF) / 255f
            val b = (hex and 0xFF) / 255f
            val hsl = reliefRgbToHsl(r, g, b)
            val back = reliefHslToRgb(hsl.hue, hsl.saturation, hsl.lightness)
            assertEquals(r, back[0], 0.003f)
            assertEquals(g, back[1], 0.003f)
            assertEquals(b, back[2], 0.003f)
        }
    }

    @Test
    fun `pemetaan tema mencakup kedelapan gaya`() {
        val start = source.indexOf("internal fun reliefTokensFor(")
        val end = source.indexOf("internal val LocalReliefTokens")
        assertTrue(start in 0 until end)
        val body = source.substring(start, end)
        for (name in listOf("AMOLED_GLASS", "RADICAL_SKEUO", "SKEUOMORPHISM", "STUDIO_EQ", "SERENE_M3", "OLD_MONEY", "SPACE", "AURORA_BOREALIS")) {
            assertTrue("gaya $name belum dipetakan", body.contains("AppThemeStyle.$name ->"))
        }
    }

    @Test
    fun `mesin relief tidak memakai blur atau bayangan Gaussian`() {
        val code = source.lines().filterNot {
            val t = it.trim()
            t.startsWith("//") || t.startsWith("*") || t.startsWith("/*")
        }.joinToString("\n")
        for (banned in listOf("BlurMaskFilter", "RenderEffect", ".blur(", "Modifier.shadow(", ".shadow(", "indication", "ripple")) {
            assertFalse("dilarang di mesin relief: $banned", code.contains(banned))
        }
    }

    @Test
    fun `tombol tekan membaca state di fase gambar bukan komposisi`() {
        val start = source.indexOf("internal fun Modifier.reliefPush(")
        assertTrue(start >= 0)
        val body = source.substring(start, source.indexOf("internal fun ReliefGroove("))
        assertTrue(body.contains("onDrawWithContent"))
        assertTrue(body.contains("pressed.value"))
        assertFalse(body.contains("collectIsPressedAsState"))
    }

    /** Batch 378: log GPU-bound (gpu p50 43,4 ms) -> dekorasi relief dipanggang ke bitmap, bukan 5-9 path + clip per frame. */
    @Test
    fun `dekorasi relief dipanggang ke bitmap dengan cadangan gambar path langsung`() {
        val raised = source.indexOf("internal fun Modifier.reliefRaised(")
        val recessed = source.indexOf("internal fun Modifier.reliefRecessed(")
        val push = source.indexOf("internal fun Modifier.reliefPush(")
        val groove = source.indexOf("internal fun ReliefGroove(")
        assertTrue(raised in 0 until recessed && recessed < push && push < groove)
        val raisedBody = source.substring(raised, recessed)
        val recessedBody = source.substring(recessed, push)
        val pushBody = source.substring(push, groove)
        assertTrue(raisedBody.contains("bakeRelief(") && raisedBody.contains("drawImage(image)") && raisedBody.contains("drawSlab(slab)"))
        assertTrue(recessedBody.contains("bakeRelief(") && recessedBody.contains("drawImage(image)") && recessedBody.contains("drawWell(well)"))
        assertTrue(pushBody.contains("bakeRelief(") && pushBody.contains("drawSlab(rest)") && pushBody.contains("drawWell(down)"))
        assertTrue(source.contains("private object ReliefBitmapStore"))
        assertTrue(source.contains("RELIEF_MAX_BITMAP_PIXELS"))
        assertTrue(source.contains("RELIEF_STORE_MAX_BYTES"))
    }

    // ---- Batch 390: Aurora Borealis Fase 1 (adopsi `docs/Aurora_Borealis_Theme_Config.txt`) ----

    @Test
    fun `aurora borealis fase 1 terdaftar penuh memakai palet spesifikasi dan tanpa animasi`() {
        assertEquals("aurora_borealis", PrefsHelper.APP_THEME_AURORA_BOREALIS)
        val themeSource = checkNotNull(
            listOf("src/main/java/com/audioenhancer/booster/Theme.kt", "app/src/main/java/com/audioenhancer/booster/Theme.kt")
                .map { File(it) }.firstOrNull { it.isFile }?.readText()
        ) { "Theme.kt tidak ditemukan" }
        val start = themeSource.indexOf("val BorealVoid")
        val end = themeSource.indexOf("val BorealSkeuTokens = SkeuTokens(")
        assertTrue(start in 0 until end)
        val block = themeSource.substring(start, end).lines().filterNot { it.trim().startsWith("//") || it.trim().startsWith("*") || it.trim().startsWith("/*") }.joinToString("\n")
        for (hex in listOf(
            "0xFF050811", "0xFF090E1A", "0xFF0F172A", "0xFF16213A", "0xFF060A14", "0xFF1E2C4D",
            "0xFF00F5A0", "0xFF00D9F5", "0xFF0ABFBC", "0xFFE6F1FF", "0xFF94A3B8", "0xFF64748B",
            "0xFF041019", "0xFF1E293B", "0xFF2D3B55", "0xFFF43F5E"
        )) {
            assertTrue("warna spesifikasi $hex hilang", block.contains(hex))
        }
        for (banned in listOf("animate", "InfiniteTransition", "BlurMaskFilter", "RenderEffect", ".blur(")) {
            assertFalse("dilarang di tema Aurora Borealis: $banned", block.contains(banned))
        }
        assertTrue("BorealDepth harus di atas BorealSkeuTokens (inisialisasi berurutan)", themeSource.indexOf("val BorealDepth = DepthStyle(") in 0 until end)
        for (wired in listOf(
            "themeStyle == AppThemeStyle.AURORA_BOREALIS -> borealColorsFor(phase)", // Batch 420: fase warna (Fase 0 = BorealDarkColors apa adanya)
            "AppThemeStyle.AURORA_BOREALIS -> borealSkeuTokensFor(phase)",
            "AppThemeStyle.AURORA_BOREALIS -> BorealShapes"
        )) {
            assertTrue("kabel tema hilang: $wired", themeSource.contains(wired))
        }
    }

    // ---- Batch 391: Aurora Borealis Fase 2 (kanvas ramai terpanggang) ----

    @Test
    fun `aurora borealis kanvas ramai dipanggang sekali dalam satu layer luring tanpa animasi`() {
        fun read(rel: String): String = checkNotNull(
            listOf("src/main/java/com/audioenhancer/booster/$rel", "app/src/main/java/com/audioenhancer/booster/$rel")
                .map { File(it) }.firstOrNull { it.isFile }?.readText()
        ) { "$rel tidak ditemukan" }
        val theme = read("Theme.kt")
        val start = theme.indexOf("private fun borealDotTile(")
        val end = theme.indexOf("/** Token yang beda antar 5 varian desain")
        assertTrue(start in 0 until end)
        val body = theme.substring(start, end).lines().filterNot { it.trim().startsWith("//") || it.trim().startsWith("*") || it.trim().startsWith("/*") }.joinToString("\n")
        // ubin spesifikasi bagian 3A: 22 / 58 / 44 dp, alpha 0,11 / 0,15 / 0,36
        for (marker in listOf("borealGridTile(44f, 1f, 0x1E293B, 0.36f", "borealDotTile(58f, 1.2f, 29f + 11f, 29f + 17f, 0x00D9F5, 0.15f", "borealDotTile(22f, 1f, 11f, 11f, 0xE6F1FF, 0.11f")) {
            assertTrue("ubin spesifikasi hilang: $marker", body.contains(marker))
        }
        assertTrue("ubin dibuat sekali per density", body.contains("remember(density) { BorealCanvasTiles(density) }"))
        assertTrue("satu layer luring", body.contains("CompositingStrategy.Offscreen"))
        val order = listOf("drawRect(brush = tiles.grid)", "drawRect(brush = tiles.cyan)", "drawRect(brush = tiles.micro)").map { body.indexOf(it) }
        assertTrue("urutan lapis: kisi, bintang sian, bintang mikro", order.all { it >= 0 } && order == order.sorted())
        for (banned in listOf("animate", "InfiniteTransition", "BlurMaskFilter", "RenderEffect", ".blur(", "LaunchedEffect", "delay(")) {
            assertFalse("dilarang di kanvas Aurora Borealis: $banned", body.contains(banned))
        }
        val main = read("MainActivity.kt")
        assertTrue(main.contains("if (auroraBackdrop) BorealBackdropLayer(screenBrush, backdropGrain)"))
        assertTrue(main.contains("val flatCachedBackdrop = !cachedBackdrop && !auroraBackdrop"))
    }

    // ---- Batch 396: garis terluar ekstrusi tak lagi tampak sebagai border terpisah yang bergeser ----

    private fun lightnessOf(c: androidx.compose.ui.graphics.Color): Float = reliefRgbToHsl(c.red, c.green, c.blue).lightness

    @Test
    fun `garis terluar ekstrusi redup di semua tema antara kanvas dan permukaan`() {
        for (style in AppThemeStyle.values()) {
            val t = reliefTokensFor(style)
            val edge = lightnessOf(t.slabEdge)
            assertTrue("$style: tepi > kanvas", edge > lightnessOf(t.canvasBg) + 0.015f)
            assertTrue("$style: tepi < permukaan timbul", edge < lightnessOf(t.raisedBg))
            assertTrue("$style: tepi > dinding", edge > lightnessOf(t.extrudeWall) + 0.05f)
            assertTrue("$style: tepi jauh lebih redup dari separator 20 %", edge < lightnessOf(t.rimSeparator) - 0.03f)
        }
        assertTrue(lightnessOf(ReliefNeutralDark.slabEdge) < lightnessOf(ReliefNeutralDark.rimSeparator))
    }

    @Test
    fun `hanya empat pembangun lempeng yang memakai tepi ekstrusi dan sumur tetap memakai separator`() {
        assertEquals(4, Regex("tokens\\.slabEdge").findAll(source).count())
        val well = source.substring(source.indexOf("internal fun Modifier.reliefRecessed("), source.indexOf("internal fun Modifier.reliefPush("))
        assertTrue(well.contains("tokens.rimSeparator"))
        assertFalse(well.contains("tokens.slabEdge"))
    }

    // ---- Batch 460: elemen timbul tanpa sudut tidak digambari bingkai ----

    @Test
    fun `shape without any corner gets no raised frame`() {
        assertFalse(reliefHasCorner(floatArrayOf(32f, 32f, 32f, 32f), 8f))
        assertFalse(reliefHasCorner(floatArrayOf(8f, 8f, 8f, 8f), 8f))
    }

    @Test
    fun `shape with at least one corner keeps the raised frame`() {
        assertTrue(reliefHasCorner(floatArrayOf(36f, 36f, 6f, 6f), 8f))
        assertTrue(reliefHasCorner(floatArrayOf(0f, 0f, 0f, 0f), 8f))
    }
}
