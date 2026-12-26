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

    @Test
    fun `tangga tiga tingkat mengikuti kontrak luminansi spesifikasi`() {
        var l = 0f
        while (l <= 1f) {
            val s = reliefSteps(l)
            assertTrue("timbul +6..10 @$l", s.raised - s.canvas in 0.06f..0.10f)
            assertTrue("cekung -6..10 @$l", s.canvas - s.recessed in 0.0599f..0.10f)
            l += 0.005f
        }
    }

    @Test
    fun `token semua tema memenuhi kontrak rim dan dinding ekstrusi`() {
        // Synthwave Noir dan Subzero Cartography memakai hex spesifikasi apa adanya (rimDark lebih dekat ke kanvas): diuji terpisah.
        val derived = AppThemeStyle.values().filter { it != AppThemeStyle.SYNTHWAVE_NOIR && it != AppThemeStyle.SUBZERO_CARTOGRAPHY }.map { reliefTokensFor(it) }
        val synth = reliefTokensFor(AppThemeStyle.SYNTHWAVE_NOIR)
        assertTrue(lightnessOf(synth.rimDark) < lightnessOf(synth.recessedBg))
        assertTrue(lightnessOf(synth.raisedBg) > lightnessOf(synth.extrude1))
        assertTrue(lightnessOf(synth.extrude1) > lightnessOf(synth.extrude2))
        assertTrue(lightnessOf(synth.extrude2) > lightnessOf(synth.extrude3))
        for (t in derived + ReliefNeutralDark) {
            val canvas = lightnessOf(t.canvasBg)
            val raised = lightnessOf(t.raisedBg)
            assertTrue(lightnessOf(t.rimLight) - canvas in 0.15f..0.25f)
            assertTrue(canvas - lightnessOf(t.rimDark) in 0.09f..0.15f)
            assertTrue(raised > lightnessOf(t.extrude1))
            assertTrue(lightnessOf(t.extrude1) > lightnessOf(t.extrude2))
            assertTrue(lightnessOf(t.extrude2) > lightnessOf(t.extrude3))
        }
    }

    @Test
    fun `lapisan ekstrusi berurutan dan makin gelap ke dasar`() {
        val t = ReliefNeutralDark
        assertEquals(5, reliefRaisedLayers(t).size)
        val walls = reliefRaisedLayers(t).map { lightnessOf(it) }
        assertTrue(walls == walls.sortedDescending() && walls[0] < lightnessOf(t.raisedBg))
        val face = reliefCardStops(t).map { lightnessOf(it.second) }
        assertTrue(face == face.sortedDescending())
        assertEquals(listOf(t.extrude1, t.extrude2, t.rimLight), reliefTactileLayers(t))
        assertEquals(listOf(t.accentWall, t.accentWall, t.rimLight), reliefAccentLayers(t, 3))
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
    fun `pemetaan tema mencakup semua gaya`() {
        val start = source.indexOf("internal fun reliefTokensFor(")
        val end = source.indexOf("internal val LocalReliefTokens")
        assertTrue(start in 0 until end)
        val body = source.substring(start, end)
        for (name in listOf("AMOLED_GLASS", "RADICAL_SKEUO", "SKEUOMORPHISM", "STUDIO_EQ", "SERENE_M3", "OLD_MONEY", "SPACE", "AURORA_BOREALIS", "SYNTHWAVE_NOIR", "SUBZERO_CARTOGRAPHY")) {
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

    @Test
    fun `subzero cartography memakai hex spesifikasi lempeng datar dan kunci rim`() {
        assertEquals("subzero_cartography", PrefsHelper.APP_THEME_SUBZERO_CARTOGRAPHY)
        val t = reliefTokensFor(AppThemeStyle.SUBZERO_CARTOGRAPHY)
        assertTrue(t.flat)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF19212B), t.raisedBg)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF10161D), t.canvasBg)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF090D12), t.recessedBg)
        assertEquals(listOf(t.extrude1, t.extrude2, t.accentWall, t.extrude3, t.extrude3, t.rimLight), reliefFlatLayers(t))
        assertEquals(listOf(t.extrude2, t.accentWall, t.extrude3, t.rimLight), reliefFlatTactileLayers(t))
        assertEquals(listOf(t.accentWall, t.accentWall, t.accentWall, t.accentRim), reliefFlatAccentLayers(t))
        assertTrue(lightnessOf(t.raisedBg) > lightnessOf(t.canvasBg) && lightnessOf(t.canvasBg) > lightnessOf(t.recessedBg))
        assertTrue(lightnessOf(t.extrude1) > lightnessOf(t.extrude2) && lightnessOf(t.extrude2) > lightnessOf(t.extrude3))
    }

    /** Batch 479: properti top-level diinisialisasi berurutan; salinan tipografi di atas `AppTypography` = gagal kompilasi (CI run 509). */
    @Test
    fun `tipografi subzero dideklarasikan sesudah tipografi dasar`() {
        val theme = checkNotNull(
            listOf("src/main/java/com/audioenhancer/booster/Theme.kt", "app/src/main/java/com/audioenhancer/booster/Theme.kt")
                .map { File(it) }.firstOrNull { it.isFile }?.readText()
        ) { "Theme.kt tidak ditemukan" }
        val base = theme.indexOf("val AppTypography")
        assertTrue(base >= 0 && theme.indexOf("val SubzeroTypography") > base)
    }

    private fun lightnessOf(c: androidx.compose.ui.graphics.Color): Float = reliefRgbToHsl(c.red, c.green, c.blue).lightness

    @Test
    fun `ekstrusi bayangan dalam dan tekan hanya bergeser vertikal`() {
        assertTrue(source.contains("translate(0f, i * s.stepPx)"))
        assertTrue(source.contains("addPath(shape, Offset(0f, shiftPx))"))
        assertTrue(source.contains("translate(0f, shift)"))
    }

    @Test
    fun `tab terpilih cekung di atas bilah timbul`() {
        val rel = "src/main/java/com/audioenhancer/booster/SkeuomorphicComponents.kt"
        val components = checkNotNull(listOf(rel, "app/$rel").map { File(it) }.firstOrNull { it.isFile }?.readText())
        assertTrue(components.contains(".reliefConvex(relief, trough)"))
        assertTrue(components.contains(".reliefConcave(relief, keyShape)"))
        assertFalse(components.contains(".reliefRaised(relief, keyShape)"))
    }

    @Test
    fun `gradasi cembung menggelap ke bawah dan cekung menerang ke bawah`() {
        for (style in AppThemeStyle.values()) {
            val t = reliefTokensFor(style)
            val convex = reliefConvexStops(t).map { lightnessOf(it.second) }
            val concave = reliefConcaveStops(t).map { lightnessOf(it.second) }
            assertTrue("$style cembung", convex[0] > convex[1] && convex[1] > convex[2] && convex[2] > convex[3])
            val walls = reliefWallColors(t).map { lightnessOf(it) }
            assertTrue("$style dinding", walls == walls.sortedDescending() && walls[0] < convex[3])
            assertTrue("$style cekung", concave == concave.sorted())
        }
    }

    @Test
    fun `thumb bulat sakelar berikut ekstrusinya tetap di dalam lintasan kapsul`() {
        val trackRadius = 26f / 2f
        val thumbRadius = RELIEF_SWITCH_THUMB.value / 2f
        val dx = trackRadius - (RELIEF_SWITCH_PAD.value + thumbRadius)
        val dy = reliefTactileLayers(ReliefNeutralDark).size.toFloat()
        assertTrue(kotlin.math.sqrt(dx * dx + dy * dy) + thumbRadius <= trackRadius)
        assertEquals(46f, RELIEF_SWITCH_PAD.value * 2f + RELIEF_SWITCH_THUMB.value + 20f, 0f)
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
