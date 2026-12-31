package com.audioenhancer.booster

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 400 — tab Tampilan TIDAK boleh gulir vertikal (lanjutan B399): tab hanya 2 ubin (Warna ikut wallpaper = ubin sakelar, Gaya Tampilan = ubin
 * navigasi); grid 7 ubin gaya + sheet dipindah UTUH ke halaman penuh `TampilanDestination`. JVM murni: tes teks sumber untuk kontrak yang tidak terlihat kompiler.
 */
class TampilanNavigationTest {

    private fun module(relative: String): String {
        val f = listOf(File(relative), File("app/$relative")).first { it.isFile }
        return f.readText()
    }

    private val boosterSource: String by lazy { module("src/main/java/com/audioenhancer/booster/BoosterScreen.kt") }
    private val stringsId: String by lazy { module("src/main/res/values/strings.xml") }
    private val stringsEn: String by lazy { module("src/main/res/values-en/strings.xml") }

    private fun code(source: String): String =
        source.replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "").replace(Regex("//[^\n]*"), "")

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
    fun `tampilan tab page is only the hub`() {
        val src = code(boosterSource)
        val tab = bodyOf(src, "fun TabPageContent(page: Int) {")
        val case1 = tab.substringAfter("1 -> {").substringBefore("2 -> {")
        assertTrue(case1.contains("TampilanHub()"))
        listOf("ControlTile(", "SkeuBottomSheet(", "SkeuCard", "toggleable(").forEach {
            assertFalse("tab Tampilan tak boleh memuat $it", case1.contains(it))
        }
    }

    @Test
    fun `hub has a toggle tile for wallpaper colors and a nav tile for styles`() {
        val src = code(boosterSource)
        val hub = bodyOf(src, "fun TampilanHub() {")
        assertEquals("sakelar + gaya + skin widget + Fase warna (Aurora) + Preset layar (Retro); dua terakhir saling eksklusif", 5, Regex("KontrolNavTile\\(").findAll(hub).count())
        assertTrue(hub.contains("appThemeStyleKey == PrefsHelper.APP_THEME_AURORA_BOREALIS"))
        assertTrue(hub.contains("appThemeStyleKey == PrefsHelper.APP_THEME_RETRO_HARDWARE"))
        assertTrue("ubin warna wallpaper hanya di Android 12+", hub.contains("Build.VERSION_CODES.S"))
        assertTrue(hub.contains("onUseDynamicColorChange(on)"))
        assertTrue("sakelar tampil di ubin, bukan kartu lama", hub.contains("trailing = { SkeuSwitch(checked = useDynamicColor, onCheckedChange = null) }"))
        assertTrue(hub.contains("tampilanPage = TAMPILAN_PAGE_STYLE"))
        assertTrue("ringkasan = gaya aktif", hub.contains("R.string.tampilan_nav_style_active"))
        assertTrue(hub.contains("R.string.tampilan_nav_style_default"))
    }

    @Test
    fun `hub tiles are compact with tight spacing so the tab never overflows or scrolls`() {
        val hub = bodyOf(code(boosterSource), "fun TampilanHub() {")
        assertEquals("semua ubin varian padat (maks 4 tampil sekaligus)", 5, Regex("compact = true").findAll(hub).count())
        assertTrue("jarak ubin 6 dp (sama dgn Bantuan)", hub.contains("Arrangement.spacedBy(6.dp)"))
        assertFalse("tak ada jarak 12 dp lagi", hub.contains("Arrangement.spacedBy(12.dp)"))
    }

    @Test
    fun `retro destination is a single choice showcase of preset cards`() {
        val dest = bodyOf(code(boosterSource), "fun RetroPresetDestination() {")
        assertTrue(dest.contains("RetroPresetCard("))
        assertTrue(dest.contains("selectableGroup()"))
        assertFalse("pilihan tunggal, bukan deretan sakelar", dest.contains("SkeuSwitch("))
    }

    @Test
    fun `style grid and sheet moved whole into the destination`() {
        val src = code(boosterSource)
        val dest = bodyOf(src, "fun TampilanDestination() {")
        assertTrue(dest.contains("tampilanPage = TAMPILAN_PAGE_HUB"))
        assertTrue(dest.contains("R.string.cd_back"))
        assertTrue(dest.contains("repeat((THEME_OPTIONS.size + 1) / 2)"))
        assertTrue(dest.contains("selected = appThemeStyleKey == option.key"))
        assertTrue(dest.contains("onThemeStyleChange(if (isOn) option.key else PrefsHelper.APP_THEME_AMOLED_GLASS)"))
        assertTrue(dest.contains("SkeuBottomSheet(onDismissRequest = { themeSheet = THEME_SHEET_NONE })"))
        assertTrue(dest.contains("showSnackbar("))
    }

    @Test
    fun `page replaces the main content with back and swipe guards`() {
        val src = code(boosterSource)
        assertTrue(src.contains("var tampilanPage by rememberSaveable { mutableIntStateOf(TAMPILAN_PAGE_HUB) }"))
        assertTrue(src.contains("BackHandler(enabled = tampilanPage != TAMPILAN_PAGE_HUB) { tampilanPage = TAMPILAN_PAGE_HUB }"))
        assertTrue(src.contains("} else if (tampilanPage != TAMPILAN_PAGE_HUB) {\n        TampilanDestination()\n        } else if (bantuanPage != BANTUAN_PAGE_HUB) {"))
        assertTrue(
            "geser tab diabaikan saat halaman penuh terbuka",
            src.contains("target != selectedTabIndex && kontrolPage == KONTROL_PAGE_HUB && tampilanPage == TAMPILAN_PAGE_HUB")
        )
    }

    @Test
    fun `nav tile supports a switch without animation and strings exist in both languages`() {
        val src = code(boosterSource)
        val tile = bodyOf(src, "internal fun KontrolNavTile(")
        assertTrue(tile.contains("trailing: (@Composable () -> Unit)? = null"))
        assertTrue(tile.contains("stateDescription = stateText"))
        listOf("InfiniteTransition", "animate", "TextOverflow.Ellipsis", "BlurMaskFilter", "RenderEffect").forEach {
            assertFalse("ubin navigasi tak boleh memuat $it", tile.contains(it))
        }
        val keys = listOf("tampilan_style_title", "tampilan_nav_style_active", "tampilan_nav_style_default", "tampilan_toggle_on", "tampilan_toggle_off")
        for (strings in listOf(stringsId, stringsEn)) keys.forEach { assertTrue("string hilang: $it", strings.contains("name=\"$it\"")) }
    }
}
