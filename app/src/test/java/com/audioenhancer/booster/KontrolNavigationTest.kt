package com.audioenhancer.booster

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 399 — tab Kontrol TIDAK boleh gulir vertikal: tab hanya 2 ubin navigasi (`KontrolHub`), isi lama (Preset Cepat; ubin kontrol + sheet)
 * dipindah UTUH ke halaman penuh (`KontrolDestination`/`KontrolSections`). JVM murni: tes teks sumber untuk kontrak yang tidak terlihat kompiler.
 */
class KontrolNavigationTest {

    private fun module(relative: String): String {
        val f = listOf(File(relative), File("app/$relative")).first { it.isFile }
        return f.readText()
    }

    private val boosterSource: String by lazy { module("src/main/java/com/audioenhancer/booster/BoosterScreen.kt") }
    private val stringsId: String by lazy { module("src/main/res/values/strings.xml") }
    private val stringsEn: String by lazy { module("src/main/res/values-en/strings.xml") }

    private fun code(source: String): String =
        source.replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "").replace(Regex("//[^\n]*"), "")

    /** Isi fungsi dari penanda hingga baris penutup sebaris indentasi penanda. */
    private fun bodyOf(src: String, marker: String): String {
        val start = src.indexOf(marker)
        assertTrue("tidak ada: $marker", start >= 0)
        val lineStart = src.lastIndexOf('\n', start) + 1
        val indent = src.substring(lineStart, start)
        val end = src.indexOf("\n$indent}\n", start)
        assertTrue("penutup tak ditemukan: $marker", end > start)
        return src.substring(start, end)
    }

    @Test
    fun `kontrol tab page is only the navigation hub`() {
        val src = code(boosterSource)
        val tab = bodyOf(src, "fun TabPageContent(page: Int) {")
        val case0 = tab.substringAfter("0 -> {").substringBefore("1 -> {")
        assertTrue(case0.contains("KontrolHub()"))
        listOf("FlowRow(", "presets.forEach", "ControlTile(", "SkeuBottomSheet(", "FeatureControl(").forEach {
            assertFalse("tab Kontrol tak boleh memuat $it", case0.contains(it))
        }
        val hub = bodyOf(src, "fun KontrolHub() {")
        assertEquals("tepat 2 ubin navigasi", 2, Regex("KontrolNavTile\\(").findAll(hub).count())
        assertTrue(hub.contains("kontrolPage = KONTROL_PAGE_PRESETS"))
        assertTrue(hub.contains("kontrolPage = KONTROL_PAGE_CONTROLS"))
    }

    @Test
    fun `old kontrol content moved whole into the destination sections`() {
        val src = code(boosterSource)
        val sections = bodyOf(src, "fun KontrolSections(showPresets: Boolean, showControls: Boolean) {")
        assertTrue(sections.contains("if (showPresets) {"))
        assertTrue(sections.contains("if (showControls) {"))
        assertTrue(sections.indexOf("FlowRow(") in sections.indexOf("if (showPresets) {") until sections.indexOf("if (showControls) {"))
        assertTrue(sections.indexOf("ControlTile(") > sections.indexOf("if (showControls) {"))
        assertTrue(sections.contains("SkeuBottomSheet("))
        assertTrue(sections.contains("SkeuAlertDialog("))
        val dest = bodyOf(src, "fun KontrolDestination() {")
        assertTrue(dest.contains("kontrolPage = KONTROL_PAGE_HUB"))
        assertTrue(dest.contains("R.string.cd_back"))
        assertTrue(dest.contains("KontrolSections(showPresets = page == KONTROL_PAGE_PRESETS, showControls = page == KONTROL_PAGE_CONTROLS)"))
    }

    @Test
    fun `destination replaces the main content and back returns to the hub`() {
        val src = code(boosterSource)
        assertTrue(src.contains("var kontrolPage by rememberSaveable { mutableIntStateOf(KONTROL_PAGE_HUB) }"))
        assertTrue(src.contains("BackHandler(enabled = kontrolPage != KONTROL_PAGE_HUB) { kontrolPage = KONTROL_PAGE_HUB }"))
        assertTrue(src.contains("if (kontrolPage != KONTROL_PAGE_HUB) {\n        KontrolDestination()\n        } else if (tampilanPage != TAMPILAN_PAGE_HUB) {"))
    }

    @Test
    fun `main scroll is disabled while the content fits the screen`() {
        val src = code(boosterSource)
        assertTrue(src.contains("val mainScrollState = rememberScrollState()"))
        assertTrue(src.contains(".verticalScroll(mainScrollState, enabled = mainScrollState.maxValue > 0)"))
        assertTrue(
            "gulir utama bersebelahan dgn bantalan sistem + 22 dp (Column utama)",
            src.contains(".verticalScroll(mainScrollState, enabled = mainScrollState.maxValue > 0)\n                .navigationBarsPadding()\n                .padding(22.dp),")
        )
    }

    @Test
    fun `nav tile is static and strings exist in both languages`() {
        val src = code(boosterSource)
        val tile = bodyOf(src, "internal fun KontrolNavTile(")
        assertTrue(tile.contains("SkeuTile("))
        listOf("InfiniteTransition", "animate", "TextOverflow.Ellipsis", "BlurMaskFilter", "RenderEffect").forEach {
            assertFalse("ubin navigasi tak boleh memuat $it", tile.contains(it))
        }
        for (strings in listOf(stringsId, stringsEn)) {
            assertTrue(strings.contains("name=\"kontrol_nav_presets_active\""))
            assertTrue(strings.contains("name=\"kontrol_nav_presets_count\""))
            assertTrue(strings.contains("name=\"kontrol_nav_controls_summary\""))
            assertTrue(strings.contains("%1\$s"))
        }
    }
}
