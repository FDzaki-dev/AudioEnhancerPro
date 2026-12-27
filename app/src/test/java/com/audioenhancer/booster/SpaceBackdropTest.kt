package com.audioenhancer.booster

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Batch 330: latar kosmos Space tak boleh kembali menggambar gradien layar-penuh tiap frame (penyebab berat/fps drop saat scroll cepat). */
class SpaceBackdropTest {
    private val themeSource: String = run {
        val rel = "src/main/java/com/audioenhancer/booster/Theme.kt"
        checkNotNull(listOf(rel, "app/$rel").map { File(it) }.firstOrNull { it.isFile }?.readText()) { "Theme.kt tidak ditemukan" }
    }

    private fun backdropBody(): String {
        val start = themeSource.indexOf("internal fun Modifier.spaceCosmosBackdrop()")
        val end = themeSource.indexOf("/** Token yang beda antar 5 varian desain")
        assertTrue(start in 0 until end)
        return themeSource.substring(start, end)
    }

    @Test
    fun `nebula and planet are rendered once into cached bitmaps`() {
        val body = backdropBody()
        assertTrue(body.contains("drawWithCache"))
        assertTrue(body.contains("renderLowRes { drawSpaceNebulae() }"))
        assertTrue(body.contains("renderLowRes { drawSpacePlanet() }"))
    }

    @Test
    fun `per frame drawing keeps layer order and never draws full screen gradients live`() {
        val live = backdropBody().substringAfter("onDrawBehind")
        assertFalse(live.contains("drawSpaceNebulae"))
        assertFalse(live.contains("drawSpacePlanet()"))
        val order = listOf("drawImage(nebula", "drawSpaceStars()", "drawImage(planet", "drawSpaceOrbit()").map { live.indexOf(it) }
        assertTrue(order.all { it >= 0 })
        assertEquals(order.sorted(), order)
    }

    @Test
    fun `low resolution scale keeps the cached bitmaps small`() {
        assertTrue(SPACE_BACKDROP_SCALE > 0f && SPACE_BACKDROP_SCALE <= 0.5f)
    }

    private fun sourceOf(rel: String): String =
        checkNotNull(listOf(rel, "app/$rel").map { File(it) }.firstOrNull { it.isFile }?.readText()) { "$rel tidak ditemukan" }

    /** Batch 347: komentar baris dibuang supaya penyebutan nama fungsi di komentar tidak ikut terhitung. */
    private fun code(text: String): String = text.lines().joinToString("\n") { it.substringBefore("//") }

    @Test
    fun `cosmic orange keeps the stored theme id so saved choices stay valid`() {
        assertEquals("space", PrefsHelper.APP_THEME_SPACE)
    }

    @Test
    fun `cosmic orange name is shown in both languages`() {
        listOf("src/main/res/values/strings.xml", "src/main/res/values-en/strings.xml").forEach { rel ->
            assertTrue(rel, sourceOf(rel).contains("<string name=\"theme_style_space_title\">Cosmic Orange</string>"))
        }
    }

    @Test
    fun `live ornaments stay a handful of draw calls and never animate`() {
        val orbit = code(themeSource.substringAfter("private fun DrawScope.drawSpaceOrbit()").substringBefore("internal const val SPACE_BACKDROP_SCALE"))
        val orbitCalls = Regex("""draw(Oval|Circle|Line|Rect|Path|Image)\(""").findAll(orbit).count()
        assertTrue("panggilan gambar orbit = $orbitCalls", orbitCalls in 1..6)
        val stars = code(themeSource.substringAfter("private val SpaceStars: List<SpaceStar> = run {").substringBefore("private val SpaceStarEmber"))
        val count = checkNotNull(Regex("""List\((\d+)\)""").find(stars)) { "List(n) bintang tidak ditemukan" }.groupValues[1].toInt()
        assertTrue("jumlah bintang = $count", count in 1..150)
        val region = code(themeSource.substringAfter("// ===== Batch 324: varian ke-7").substringBefore("/** Token yang beda antar 5 varian desain"))
        assertFalse(region.contains("InfiniteTransition"))
        assertFalse(region.contains("withFrameNanos"))
        assertFalse(region.contains("animate"))
    }

    private val componentsSource: String by lazy { sourceOf("src/main/java/com/audioenhancer/booster/SkeuomorphicComponents.kt") }

    /** Batch 348: isi fungsi top-level [marker] sampai penutup `}` di awal baris pertama sesudahnya. */
    private fun bodyOf(source: String, marker: String): String {
        val start = source.indexOf(marker)
        assertTrue("$marker tidak ditemukan", start >= 0)
        val end = source.indexOf("\n}\n", start)
        assertTrue("penutup $marker tidak ditemukan", end > start)
        return source.substring(start, end)
    }

    @Test
    fun `only cosmic orange aurora borealis aurora glass neumorphism studio equalizer old money serene obsidian tide synthwave and subzero enable the card ornament`() {
        val theme = code(themeSource)
        val assignments = Regex("""\bornament\s*=\s*""").findAll(theme).count()
        assertEquals("SpaceDepth, BorealDepth, SynthwaveDepth, SubzeroDepth, dan salinan fase Boreal (B420) yang memberi ornamen, plus AuroraDepth (kaca patri) dan NeumoDepth (daun pinus), StudioEqDepth (rak), OldMoneyDepth (segel), SereneDepth (zen), GlassDepth (pasang)", 11, assignments)
        assertTrue(theme.substringAfter("val GlassDepth = DepthStyle(").substringBefore("\n)\n").contains("ornament = GlassCardOrnament"))
        assertTrue(theme.substringAfter("val SereneDepth = DepthStyle(").substringBefore("\n)\n").contains("ornament = SereneCardOrnament"))
        assertTrue(theme.substringAfter("val OldMoneyDepth = DepthStyle(").substringBefore("\n)\n").contains("ornament = OldMoneyCardOrnament"))
        assertTrue(theme.substringAfter("val StudioEqDepth = DepthStyle(").substringBefore("\n)\n").contains("ornament = StudioEqCardOrnament"))
        assertTrue(theme.substringAfter("val NeumoDepth = DepthStyle(").substringBefore("\n)\n").contains("ornament = NeumoCardOrnament"))
        assertTrue(theme.substringAfter("val AuroraDepth = DepthStyle(").substringBefore("\n)\n").contains("ornament = AuroraCardOrnament"))
        assertTrue("salinan fase memakai BorealDepth.copy", theme.contains("BorealDepth.copy(ornament = phasedOrnament"))
        val spaceDepth = theme.substringAfter("val SpaceDepth = DepthStyle(").substringBefore("\n)\n")
        assertTrue(spaceDepth.contains("ornament = SpaceCardOrnament"))
        assertTrue("SpaceCardOrnament wajib di atas SpaceDepth", theme.indexOf("val SpaceCardOrnament") in 0 until theme.indexOf("val SpaceDepth = DepthStyle("))
        // B393: Aurora Borealis memakai ornamen HUD (bukan orbit Space); Space tetap jenis bawaan (orbit).
        val borealDepth = theme.substringAfter("val BorealDepth = DepthStyle(").substringBefore("\n)\n")
        assertTrue(borealDepth.contains("ornament = BorealCardOrnament"))
        assertTrue("BorealCardOrnament wajib di atas BorealDepth", theme.indexOf("val BorealCardOrnament") in 0 until theme.indexOf("val BorealDepth = DepthStyle("))
        val borealSpec = theme.substringAfter("val BorealCardOrnament = DepthOrnament(").substringBefore("\n)\n")
        assertTrue(borealSpec.contains("kind = DepthOrnamentKind.HUD"))
        assertFalse("Space tetap orbit", theme.substringAfter("val SpaceCardOrnament = DepthOrnament(").substringBefore("\n)\n").contains("kind ="))
    }

    @Test
    fun `aurora glyph kit is static hud only and never shows tofu`() {
        val screen = code(sourceOf("src/main/java/com/audioenhancer/booster/BoosterScreen.kt"))
        val settings = code(sourceOf("src/main/java/com/audioenhancer/booster/SettingsScreen.kt"))
        listOf("internal fun AuroraGlyphCrown(", "internal fun AuroraGlyphCompass(", "internal fun AuroraGlyphDivider(").forEach { marker ->
            val fn = bodyOf(screen, marker)
            assertTrue("$marker: hanya tema HUD", fn.contains("if (spec == null || spec.kind != DepthOrnamentKind.HUD) return"))
            listOf("InfiniteTransition", "withFrameNanos", "animate", "graphicsLayer", "Ellipsis", "BlurMaskFilter").forEach {
                assertFalse("$marker tidak boleh memuat $it", fn.contains(it))
            }
            assertTrue("$marker: baris glyph tak membungkus", fn.contains("softWrap = false"))
            assertTrue("$marker: pengganti ASCII bila glyph tak ada", fn.contains("rememberAuroraGlyphsSupported()"))
        }
        assertTrue("risiko tofu diperiksa lewat hasGlyph", bodyOf(screen, "private fun rememberAuroraGlyphsSupported()").contains("hasGlyph"))
        assertTrue(screen.contains("AuroraGlyphCrown(Modifier.padding(top = 8.dp))"))
        assertTrue("pembatas ramai: satu pemisah antar-grup di layar utama, sebelum kartu visualizer", screen.indexOf("AuroraGlyphDivider() ") in 0 until screen.indexOf("val recordAudioLauncher"))
        assertEquals("pembatas ramai dipanggil tepat sekali", 1, screen.split("AuroraGlyphDivider()").size - 1)
        assertTrue("B416: tak dipakai di mode tab horizontal (viewport-fit, tanpa gulir)", screen.contains("if (!useHorizontalLayout) AuroraGlyphDivider()"))
        val pattern = screen.substringAfter("private val AURORA_DIVIDER_PATTERN = listOf(").substringBefore(")\n")
        val probe = screen.substringAfter("private val AURORA_GLYPH_PROBE = listOf(").substringBefore(")\n")
        Regex("\"(.)\"").findAll(pattern).map { it.groupValues[1] }.forEach {
            assertTrue("glyph pembatas $it wajib ada di probe tofu", probe.contains("\"$it\""))
        }
        assertTrue(settings.contains("AuroraGlyphCompass(Modifier.padding(start = 22.dp, top = 10.dp, end = 22.dp))"))
    }

    @Test
    fun `aurora item markers highlight module and secondary take no extra layout`() {
        val screen = code(sourceOf("src/main/java/com/audioenhancer/booster/BoosterScreen.kt"))
        val skeu = code(sourceOf("src/main/java/com/audioenhancer/booster/SkeuomorphicComponents.kt"))
        val perm = code(sourceOf("src/main/java/com/audioenhancer/booster/PermissionDashboard.kt"))
        val banner = bodyOf(screen, "private fun UpdateBannerIcon(")
        assertTrue("hanya HUD + glyph diperiksa sekali", banner.contains("DepthOrnamentKind.HUD") && banner.contains("remember(hud)") && banner.contains("hasGlyph(\"✦\")"))
        assertTrue("slot SAMA dgn ikon lama 18 dp", Regex("Modifier\\.size\\(18\\.dp\\)").findAll(banner).count() == 2)
        assertTrue("fallback = ikon SystemUpdate lama", banner.contains("Icons.Filled.SystemUpdate"))
        assertTrue("dekoratif: tanpa semantik", banner.contains("clearAndSetSemantics"))
        assertTrue("dipakai di banner", bodyOf(screen, "private fun UpdateBanner(").contains("UpdateBannerIcon()"))
        val tile = bodyOf(screen, "internal fun KontrolNavTile(")
        assertTrue("lencana segi enam hanya HUD", tile.contains("if (hud) BorealHexShape else RoundedCornerShape(if (compact) 12.dp else 16.dp)"))
        assertTrue("ukuran lencana tak berubah", tile.contains("Modifier.size(badgeSize).clip(badgeShape)"))
        val hex = screen.substringAfter("private val BorealHexShape = GenericShape {").substringBefore("\n}\n")
        assertEquals("6 titik segi enam", 1, Regex("moveTo").findAll(hex).count())
        assertEquals(5, Regex("lineTo").findAll(hex).count())
        val prefix = bodyOf(skeu, "internal fun borealSecondaryPrefix(")
        assertTrue(prefix.contains("DepthOrnamentKind.HUD") && prefix.contains("remember(hud)") && prefix.contains("hasGlyph(\"❖\")"))
        assertTrue("tema lain = string kosong", prefix.contains("else \"\""))
        assertTrue("dipakai di baris izin", bodyOf(perm, "private fun PermissionRow(").contains("borealSecondaryPrefix() + body"))
        listOf(banner, prefix, hex).forEach { part ->
            listOf("InfiniteTransition", "withFrameNanos", "animate", "graphicsLayer", "Ellipsis", "BlurMaskFilter").forEach {
                assertFalse("penanda tidak boleh memuat $it", part.contains(it))
            }
        }
        assertTrue("glyph panah ubin juga dekoratif", bodyOf(screen, "private fun NavTileChevron(").contains("clearAndSetSemantics"))
    }

    @Test
    fun `aurora action marker replaces only the nav tile chevron in the same slot and falls back to the icon`() {
        val screen = code(sourceOf("src/main/java/com/audioenhancer/booster/BoosterScreen.kt"))
        val chevron = bodyOf(screen, "private fun NavTileChevron(")
        assertTrue("hanya tema HUD", chevron.contains("DepthOrnamentKind.HUD"))
        assertTrue("glyph diperiksa sekali lewat hasGlyph", chevron.contains("remember(hud)") && chevron.contains("hasGlyph(\"▸\")"))
        assertTrue("font tanpa glyph = ikon panah lama", chevron.contains("Icons.AutoMirrored.Filled.KeyboardArrowRight"))
        assertTrue("slot SAMA dgn ikon (0 dp tambahan)", chevron.contains("if (compact) 24.dp else 28.dp") && chevron.contains("Modifier.size(side)"))
        assertTrue("1 baris tanpa membungkus", chevron.contains("maxLines = 1") && chevron.contains("softWrap = false"))
        listOf("InfiniteTransition", "withFrameNanos", "animate", "graphicsLayer", "Ellipsis", "BlurMaskFilter").forEach {
            assertFalse("penanda tidak boleh memuat $it", chevron.contains(it))
        }
        val tile = bodyOf(screen, "internal fun KontrolNavTile(")
        assertTrue(tile.contains("NavTileChevron(accent = accent, compact = compact)"))
        assertFalse("ikon panah dipindah ke NavTileChevron", tile.contains("KeyboardArrowRight"))
    }

    @Test
    fun `aurora corner badge is static hud only with its own tofu probe and no extra height`() {
        val screen = code(sourceOf("src/main/java/com/audioenhancer/booster/BoosterScreen.kt"))
        val settings = code(sourceOf("src/main/java/com/audioenhancer/booster/SettingsScreen.kt"))
        val fn = bodyOf(screen, "internal fun AuroraGlyphBadge(")
        assertTrue("hanya tema HUD", fn.contains("if (spec == null || spec.kind != DepthOrnamentKind.HUD) return"))
        listOf("InfiniteTransition", "withFrameNanos", "animate", "graphicsLayer", "Ellipsis", "BlurMaskFilter").forEach {
            assertFalse("lencana tidak boleh memuat $it", fn.contains(it))
        }
        assertTrue("1 baris tanpa membungkus", fn.contains("maxLines = 1") && fn.contains("softWrap = false"))
        assertTrue("pengganti ASCII bila glyph tak ada", fn.contains("rememberAuroraBadgeSupported()") && fn.contains("AURORA_BADGE_TEXT_ASCII"))
        assertTrue("probe tofu khusus lencana memeriksa kurung sudut", bodyOf(screen, "private fun rememberAuroraBadgeSupported()").contains("hasGlyph"))
        val probe = screen.substringAfter("private val AURORA_BADGE_PROBE = listOf(").substringBefore(")\n")
        assertTrue(probe.contains("「") && probe.contains("」"))
        assertTrue("teks memakai escape untuk dua garis miring (tes pembuang komentar)", screen.contains("POLAR-DARK \\u002F\\u002F v2.0"))
        assertTrue("dipanggil di baris judul Pengaturan yang sudah ada (0 dp tinggi tambahan)", settings.contains("AuroraGlyphBadge(Modifier.weight(1f).padding(start = 8.dp))"))
        assertEquals("hanya satu pemanggilan", 1, settings.split("AuroraGlyphBadge(").size - 1)
    }

    @Test
    fun `hud ornament is baked with the plate as three static draw calls`() {
        val src = code(componentsSource)
        val draw = bodyOf(src, "private fun DrawScope.drawHudOrnament(")
        val calls = Regex("""\bdraw(Arc|Path|Circle|Line|Rect|Image|Oval|Points)\(""").findAll(draw).count()
        assertEquals("panggilan gambar ornamen HUD", 3, calls)
        val region = bodyOf(src, "private fun buildHudOrnament(") + draw
        listOf("InfiniteTransition", "withFrameNanos", "animate", "BlurMaskFilter", "graphicsLayer", "saveLayer", "for (", "while (").forEach {
            assertFalse("ornamen HUD tidak boleh memuat $it", region.contains(it))
        }
        assertTrue("pelat kecil dilewati", region.contains("if (w < 150f * d || h < 64f * d) return null"))
        // Jenis menentukan jalur: orbit hanya untuk ORBIT, HUD hanya untuk HUD; HUD ikut dipanggang bersama pelat.
        assertTrue(src.contains("ornamentSpec.kind == DepthOrnamentKind.ORBIT"))
        assertTrue(src.contains("ornamentSpec.kind == DepthOrnamentKind.HUD"))
        assertTrue(src.contains("val worthBaking = ornament != null || hud != null"))
        val ops = src.substringAfter("val ops: DrawScope.() -> Unit = {").substringBefore("if (parts.front) {")
        assertTrue(ops.indexOf("drawCardOrnament(ornament)") in 0 until ops.indexOf("drawHudOrnament(hud)"))
        assertTrue(ops.indexOf("drawHudOrnament(hud)") in 0 until ops.indexOf("drawPath(framePath"))
        // Knob daya tanpa orbit pada HUD; divider label seksi berornamen.
        assertTrue(src.contains("if (spec.kind != DepthOrnamentKind.ORBIT) this else drawWithCache"))
        assertTrue(bodyOf(src, "private fun SectionFlourish(").contains("DepthOrnamentKind.HUD"))
    }

    @Test
    fun `card ornament is drawn only on plates and behind the content`() {
        val code = code(componentsSource)
        assertTrue(code.contains("DepthPartsPlate = DepthParts(face = true, grain = true, frame = true, front = false, ornament = true)"))
        val ops = code.substringAfter("val ops: DrawScope.() -> Unit = {").substringBefore("if (parts.front) {")
        val order = listOf("drawImage(face", "drawRect(brush = DepthGrainBrush", "drawCardOrnament(ornament)", "drawPath(framePath", "for (f in facets)").map { ops.indexOf(it) }
        assertTrue("urutan lapisan pelat: $order", order.all { it >= 0 } && order == order.sorted())
        assertFalse(ops.contains("buildCardOrnament"))
    }

    @Test
    fun `card ornament stays light and never animates`() {
        val draw = code(bodyOf(componentsSource, "private fun DrawScope.drawCardOrnament("))
        val calls = Regex("""\bdraw(Arc|Path|Circle|Line|Rect|Image|Oval|Points)\(""").findAll(draw).count()
        assertTrue("panggilan gambar ornamen kartu = $calls", calls in 1..12)
        val region = code(bodyOf(componentsSource, "private fun buildCardOrnament(") + draw)
        listOf("InfiniteTransition", "withFrameNanos", "animate", "BlurMaskFilter", "graphicsLayer", "saveLayer").forEach {
            assertFalse("ornamen kartu tidak boleh memuat $it", region.contains(it))
        }
        assertTrue("pelat kecil (snackbar) dilewati", region.contains("if (w < 150f * d || h < 64f * d) return null"))
    }

    @Test
    fun `section label and power knob get ornaments only when the depth style has one`() {
        val src = code(componentsSource)
        val label = bodyOf(src, "internal fun SectionLabel(")
        assertTrue(label.contains("LocalSkeuTokens.current.depth?.ornament"))
        assertTrue("tema tanpa ornamen = Text polos", label.contains("if (ornament == null) {"))
        val power = bodyOf(src, "internal fun SkeuPowerButton(")
        assertTrue(power.contains("val knobOrnament = depth?.ornament"))
        assertTrue(power.contains("if (knobOrnament != null) {"))
        listOf("private fun Modifier.depthKnobOrbit(", "private fun SectionFlourish(").forEach { marker ->
            val fn = bodyOf(src, marker)
            val calls = Regex("""\bdraw(Arc|Path|Circle|Line|Rect|Image|Oval|Points)\(""").findAll(fn).count()
            assertTrue("$marker = $calls panggilan gambar", calls in 1..4)
            listOf("InfiniteTransition", "withFrameNanos", "animate", "BlurMaskFilter", "graphicsLayer", "saveLayer").forEach {
                assertFalse("$marker tidak boleh memuat $it", fn.contains(it))
            }
        }
    }

    @Test
    fun `card ornament stays sparse and varied instead of dense and uniform`() {
        val build = code(bodyOf(componentsSource, "private fun buildCardOrnament("))
        listOf("midCount", "motif", "OrnamentRng(", "prevMotif").forEach {
            assertTrue("buildCardOrnament wajib memuat $it", build.contains(it))
        }
        listOf("railStep", "moduleStep", "glows", "drawPoints").forEach {
            assertFalse("pola rapat/seragam $it sudah dibuang (B351)", build.contains(it))
        }
        assertTrue("aksen tengah dibatasi", build.contains("coerceIn(0, 6)"))
        assertTrue("debu jarang dan dibatasi", build.contains("coerceIn(3, 22)"))
        val draw = code(bodyOf(componentsSource, "private fun DrawScope.drawCardOrnament("))
        assertEquals("gambar ornamen tanpa loop", 0, Regex("""\bfor \(|\bwhile \(""").findAll(draw).count())
        assertFalse(draw.contains("drawPoints"))
    }
    // ---- Batch 352: beban render (keluhan stuttering) = lapisan statis di-cache sebagai tekstur GPU ----

    private val mainSource: String by lazy { sourceOf("src/main/java/com/audioenhancer/booster/MainActivity.kt") }

    @Test
    fun `ornament theme cards are cached as one offscreen layer and other themes keep the plain clip`() {
        val src = code(componentsSource)
        val helper = bodyOf(src, "private fun depthPlateLayer(")
        assertTrue(helper.contains("CompositingStrategy.Offscreen"))
        assertTrue(helper.contains("this.clip = true"))
        listOf("internal fun SkeuCard(", "internal fun SkeuTintedCard(").forEach { marker ->
            val fn = bodyOf(src, marker)
            assertTrue("$marker: layer hanya bila ada ornamen", fn.contains("if (depth.ornament != null) remember(shape) { depthPlateLayer(shape) } else null"))
            assertTrue("$marker: tema lain tetap clip(shape)", fn.contains("Modifier.graphicsLayer(plateLayer) else Modifier.clip(shape)"))
            assertTrue("$marker: lempeng relief (ekstrusi) di Box luar layer", fn.indexOf("reliefRaised") in 0 until fn.indexOf("Modifier.graphicsLayer(plateLayer)"))
        }
    }

    @Test
    fun `cosmic backdrop is one offscreen layer in a sibling behind the content`() {
        val layer = bodyOf(code(themeSource), "internal fun SpaceBackdropLayer(")
        assertTrue(layer.contains("CompositingStrategy.Offscreen"))
        assertTrue(layer.indexOf("background(screenBrush)") in 0 until layer.indexOf(".spaceCosmosBackdrop()"))
        val main = code(mainSource)
        assertTrue(main.contains("if (cachedBackdrop) SpaceBackdropLayer(screenBrush, backdropGrain)"))
        assertEquals("kosmos tidak lagi dipasang di Surface", 0, Regex("""Modifier\.spaceCosmosBackdrop\(\)""").findAll(main).count())
        val surface = main.substringAfter("Surface(").substringBefore("color = Color.Transparent")
        assertFalse("padding aman pindah ke Box isi", surface.contains("safeDrawingPadding"))
        assertTrue(main.indexOf("SpaceBackdropLayer(screenBrush") < main.indexOf("Box(Modifier.fillMaxSize().safeDrawingPadding())"))
    }

    @Test
    fun `layer caching adds no animation and the plate layer is never inside the draw lambdas`() {
        val draws = code(bodyOf(componentsSource, "private fun buildCardOrnament(") + bodyOf(componentsSource, "private fun DrawScope.drawCardOrnament("))
        assertFalse(draws.contains("CompositingStrategy"))
        val region = code(themeSource.substringAfter("// ===== Batch 324: varian ke-7").substringBefore("/** Token yang beda antar 5 varian desain"))
        assertFalse(region.contains("InfiniteTransition"))
    }

    // ---- Batch 379: latar tema berkedalaman non-Space juga satu layer luring (gulir telat; log 19 Des 2026 = gpu p50 13,1 ms) ----

    @Test
    fun `depth themes other than space cache the flat backdrop as one offscreen layer behind the content`() {
        val main = code(mainSource)
        // B392: sejak B391 Aurora Borealis punya layer luring sendiri (`BorealBackdropLayer`) dan dikecualikan dari latar datar.
        assertTrue(main.contains("val flatCachedBackdrop = !cachedBackdrop && !auroraBackdrop && !synthBackdrop && !subzeroBackdrop && LocalSkeuTokens.current.depth != null"))
        assertTrue(main.contains("if (cachedBackdrop || flatCachedBackdrop || auroraBackdrop || synthBackdrop || subzeroBackdrop) {"))
        assertTrue(main.contains("if (flatCachedBackdrop) FlatBackdropLayer(screenBrush, backdropGrain)"))
        assertTrue(main.contains("if (auroraBackdrop) BorealBackdropLayer(screenBrush, backdropGrain)"))
        assertTrue(main.indexOf("FlatBackdropLayer(screenBrush") < main.indexOf("Box(Modifier.fillMaxSize().safeDrawingPadding())"))
        val layer = bodyOf(main, "private fun FlatBackdropLayer(")
        assertTrue(layer.contains("CompositingStrategy.Offscreen"))
        assertTrue(layer.indexOf("background(screenBrush)") in 0 until layer.indexOf("skeuBackdropGrain"))
        assertFalse("kosmos hanya milik tema Space", layer.contains("spaceCosmosBackdrop"))
        assertFalse("tanpa animasi", layer.contains("InfiniteTransition"))
    }

    // ---- Batch 386 (Fase 6): butiran + alur ukir + ornamen dipertahankan di atas relief dan dipanggang sekali ----

    @Test
    fun `relief cards keep grain frame and ornament on every depth theme`() {
        val src = code(componentsSource)
        assertTrue(src.contains("DepthPartsRelief = DepthParts(face = false, grain = true, frame = true, front = false, ornament = true, bevel = false)"))
        assertFalse("nama lama dibuang", src.contains("DepthPartsOrnament"))
        listOf("internal fun SkeuCard(", "internal fun SkeuTintedCard(").forEach { marker ->
            val fn = bodyOf(src, marker)
            assertTrue("$marker: dekorasi relief di semua tema berkedalaman", fn.contains(".depthPlateSurface(depth, tokens.cardRadius, DepthPartsRelief,"))
            assertFalse("$marker: tak lagi hanya tema berornamen", fn.contains("if (depth.ornament != null) Modifier.depthPlateSurface"))
        }
    }

    @Test
    fun `plate decoration is baked once into a cached bitmap with a pixel and byte cap`() {
        val src = code(componentsSource)
        val plate = bodyOf(src, "private fun Modifier.depthPlateSurface(")
        assertTrue(plate.contains("DepthStoreKey(5, bakedWidth, bakedHeight"))
        assertTrue(plate.contains("CanvasDrawScope().draw("))
        assertTrue(plate.contains("DEPTH_DECOR_MAX_PIXELS"))
        assertTrue("overlay depan tak dipanggang", plate.contains("!parts.front && worthBaking"))
        assertTrue("per frame hanya 1 drawImage", plate.contains("onDrawBehind { drawImage(baked) }"))
        assertTrue("fallback gambar langsung tetap ada", plate.contains("onDrawBehind(ops)"))
        listOf("BlurMaskFilter", "RenderEffect", "InfiniteTransition").forEach { assertFalse("dekorasi pelat tidak boleh memuat $it", plate.contains(it)) }
        val store = bodyOf(src, "private object DepthBitmapStore {")
        assertTrue(store.contains("MAX_ENTRIES") && store.contains("MAX_BYTES"))
    }

    // ---- Batch 387 (Fase 6b): sisa mesin bayangan Gaussian lama + switch lama dibuang ----

    @Test
    fun `legacy gaussian shadow engine and legacy switch stay removed`() {
        val src = code(componentsSource)
        listOf(
            "LegacySkeuSwitch", "depthCastShadow", "depthWellInner", "depthWellLip", "depthDome", "depthRingRim",
            "depthKnobFace", "depthPillRim", "DepthKnobShadow", "renderDepthCastShadow", "renderDepthWellInner"
        ).forEach { assertFalse("mesin lama sudah dibuang (B387): $it", src.contains(it)) }
        val switch = bodyOf(src, "internal fun SkeuSwitch(")
        assertTrue("SkeuSwitch langsung memanggil ReliefSwitch", switch.contains("ReliefSwitch(checked, onCheckedChange, modifier, accentColor, enabled)"))
        assertFalse("tanpa cabang tema tanpa kedalaman", switch.contains("depth"))
    }

    // ---- Batch 388 (Fase 6b, arahan user: seluruh dekorasi dipertahankan, dipanggang sekali) ----

    @Test
    fun `dialog bottom sheet and pressed tile carry the baked relief decoration`() {
        val src = code(componentsSource)
        listOf("internal fun SkeuAlertDialog(", "internal fun SkeuBottomSheet(", "internal fun SkeuTile(").forEach { marker ->
            val fn = bodyOf(src, marker)
            assertTrue("$marker: dekorasi relief dipanggang", fn.contains("depthPlateSurface(depth, ") && fn.contains("DepthPartsRelief"))
        }
        val sheet = bodyOf(src, "internal fun SkeuBottomSheet(")
        assertTrue("dekorasi sheet di luar area gulir", sheet.indexOf("depthPlateSurface") in 0 until sheet.indexOf("verticalScroll"))
    }

    // ---- Batch 389 (Fase 6b): tombol/pil, tombol daya, tab = dekorasi di dalam isi reliefPush, dipanggang sekali ----

    @Test
    fun `keys power button and tab carry baked decoration that moves with the pressed face`() {
        val src = code(componentsSource)
        val key = bodyOf(src, "private fun DepthKeyBox(")
        assertTrue("dekorasi kunci SETELAH reliefPush (ikut bergeser saat ditekan)", key.indexOf("reliefPush(") in 0 until key.indexOf("depthPlateSurface("))
        assertTrue(key.contains("DepthPartsRelief") && key.contains("DepthPartsGrain"))
        val power = bodyOf(src, "internal fun SkeuPowerButton(")
        assertTrue("dekorasi tombol daya SETELAH reliefPush", power.indexOf("reliefPush(") in 0 until power.indexOf("depthPlateSurface("))
        val tab = bodyOf(src, "internal fun SkeuTabBar(")
        assertTrue(tab.contains("depthPlateSurface(depth, keyCorner, DepthPartsRelief)"))
        assertTrue(tab.contains("depthPlateSurface(depth, depth.panelCorner, DepthPartsGrain)"))
        assertTrue("butiran saja tanpa alur ukir/ornamen", code(componentsSource).contains("DepthPartsGrain = DepthParts(face = false, grain = true, frame = false, front = false, ornament = false, bevel = false)"))
        assertTrue(bodyOf(src, "private object DepthBitmapStore {").contains("MAX_ENTRIES = 192"))
    }

    // ---- Batch 397: siku HUD mengikuti radius sudut (video HP 19 Des 2026: siku mepet busur) ----

    @Test
    fun `hud bracket inset follows the corner radius and never drops below five dp`() {
        assertEquals(5f, hudBracketInset(0f, 1f), 1e-4f)
        assertEquals(6.70f, hudBracketInset(12f, 1f), 0.05f)
        assertEquals(7.87f, hudBracketInset(16f, 1f), 0.05f)
        assertEquals("skala density: 2x px -> 2x inset", 2f * hudBracketInset(12f, 1f), hudBracketInset(24f, 2f), 1e-3f)
        assertTrue(hudBracketInset(40f, 1f) > hudBracketInset(12f, 1f))
        // Titik sudut siku selalu >= 4,5 dp dari busur: r(1 - akar2) + akar2 x e.
        for (r in listOf(8f, 12f, 16f, 20f)) {
            val e = hudBracketInset(r, 1f)
            assertTrue("r=$r", r * (1f - 1.4142135f) + 1.4142135f * e >= 4.5f - 1e-3f)
        }
        val src = code(componentsSource)
        val build = bodyOf(src, "private fun buildHudOrnament(")
        assertTrue(build.contains("hudBracketInset(radiusTl, d)"))
        assertTrue(build.contains("hudBracketInset(radiusBr, d)"))
        assertTrue(src.contains("buildHudOrnament(ornamentSpec, w, h, density, cornerPx?.get(0) ?: c, cornerPx?.get(2) ?: c)"))
    }

    // ---- Batch 398: penanda item Aurora Borealis pada label seksi ----

    @Test
    fun `section label gets the primary item marker only on hud themes and only when the glyph exists`() {
        val src = code(componentsSource)
        val label = bodyOf(src, "internal fun SectionLabel(")
        assertTrue(label.contains("if (ornament.kind == DepthOrnamentKind.HUD && rememberItemMarkerSupported())"))
        assertTrue(label.contains("\"\u25C8\"") || label.contains("\"◈\""))
        // Jalur tanpa ornamen (tema lain) tetap Text polos: penanda hanya di cabang berornamen.
        assertTrue(label.indexOf("rememberItemMarkerSupported()") > label.indexOf("} else {"))
        assertTrue(src.contains("private fun rememberItemMarkerSupported(): Boolean = remember { android.graphics.Paint().hasGlyph("))
        assertFalse("tanpa animasi", label.contains("animate"))
    }

    // ---- Batch 405: knob tiap tema = siluet unik + motif ukiran statis (permintaan user: knob "generik & hampa") ----

    @Test
    fun `every depth theme carries its own knob decor drawn once in the draw cache`() {
        val theme = code(themeSource)
        // B421: `buildBorealSkeuTokens` menyalin BorealDepth dgn `knobDecor = phasedKnob` (salinan fase, bukan profil kedalaman ke-9): dikecualikan dari hitungan profil.
        val assigned = Regex("""\bknobDecor\s*=\s*(\w+)""").findAll(theme).map { it.groupValues[1] }.filter { it != "phasedKnob" }.toList()
        assertEquals("10 profil kedalaman = 10 dekor knob", 10, assigned.size)
        assertEquals("tiap tema punya objek dekor sendiri", 10, assigned.toSet().size)
        val motifs = assigned.map { name ->
            val decl = theme.substringAfter("val $name = DepthKnobDecor(").substringBefore("\n")
            checkNotNull(Regex("""DepthKnobMotif\.(\w+)""").find(decl)) { "motif $name tidak ditemukan" }.groupValues[1]
        }
        assertEquals("motif tiap tema BEDA", 10, motifs.toSet().size)
        assigned.forEach { name ->
            assertTrue(
                "$name wajib di atas profil pemakainya (inisialisasi berurutan)",
                theme.indexOf("val $name = DepthKnobDecor(") in 0 until theme.indexOf("knobDecor = $name")
            )
        }
        assertFalse("knob Cosmic Orange bukan potong-sudut lagi (itu bahasa Serene)", theme.substringAfter("val SpaceKnobShape: Shape = ").substringBefore("\n").contains("CutCornerShape"))
        assertFalse("knob Old Money bukan persegi chamfer 12% lagi", theme.substringAfter("val OldMoneyKnobShape: Shape = ").substringBefore("\n").contains("percent = 12"))
        assertTrue("knob Aurora Borealis = pelat instrumen berpojok terpotong", theme.substringAfter("val BorealKnobShape: Shape = ").substringBefore("\n").contains("CutCornerShape"))

        val src = code(componentsSource)
        val modifier = bodyOf(src, "private fun Modifier.depthKnobMotif(")
        assertTrue(modifier.contains("depthDraw(\"knobMotif\""))
        assertTrue("geometri dibangun di blok cache, gambar hanya mengulang lapis", modifier.contains("buildKnobMotif(") && modifier.contains("onDrawBehind"))
        assertFalse("fase gambar tak boleh membangun Path", modifier.contains("Path()"))
        listOf("remember", "animate", "InfiniteTransition", "withFrameNanos", "Offscreen", "blur", "RenderEffect").forEach { banned ->
            assertFalse("motif knob statis: tanpa $banned", modifier.contains(banned) || bodyOf(src, "private fun buildKnobMotif(").contains(banned))
        }
        val power = bodyOf(src, "internal fun SkeuPowerButton(")
        assertTrue("motif tombol daya SETELAH butiran, di dalam isi reliefPush", power.indexOf("depthPlateSurface(") in 0 until power.indexOf("depthKnobMotif(depth, shape, compact = false)"))
        val thumb = bodyOf(src, "private fun SkeuSliderThumb(")
        assertTrue("motif thumb slider SETELAH lempeng relief", thumb.indexOf("reliefRaised(") in 0 until thumb.indexOf("depthKnobMotif(depth, shape, compact = true)"))
        assertFalse("thumb switch 16 dp tetap polos", bodyOf(src, "private fun ReliefSwitch(").contains("depthKnobMotif"))
    }
}
