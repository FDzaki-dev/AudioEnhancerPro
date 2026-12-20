package com.audioenhancer.booster

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 401 — tab Bantuan TIDAK boleh gulir vertikal (lanjutan B399/B400): tab hanya 3 ubin (Izin baterai & autostart, Izin DUMP, Penjelasan fitur);
 * kartu baterai dan `DumpAccessCard` dipindah UTUH ke halaman penuh `BantuanDestination`. JVM murni: tes teks sumber untuk kontrak yang tak terlihat kompiler.
 */
class BantuanNavigationTest {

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
    fun `bantuan tab page is only the hub`() {
        val src = code(boosterSource)
        val tab = bodyOf(src, "fun TabPageContent(page: Int) {")
        val case2 = tab.substringAfter("2 -> {").substringBefore("3 -> {")
        assertTrue(case2.contains("BantuanHub()"))
        listOf("SkeuCard", "DumpAccessCard()", "SkeuOutlinedButton(", "SkeuTextButton(").forEach {
            assertFalse("tab Bantuan tak boleh memuat $it", case2.contains(it))
        }
    }

    @Test
    fun `hub has exactly three tiles wired to pages and help`() {
        val src = code(boosterSource)
        val hub = bodyOf(src, "fun BantuanHub() {")
        assertEquals(3, Regex("KontrolNavTile\\(").findAll(hub).count())
        assertTrue(hub.contains("bantuanPage = BANTUAN_PAGE_BATTERY"))
        assertTrue(hub.contains("bantuanPage = BANTUAN_PAGE_DUMP"))
        assertTrue("ubin penjelasan fitur membuka layar Bantuan yang ada", hub.contains("onClick = onOpenHelp"))
        assertTrue("ringkasan baterai dari status nyata", hub.contains("backgroundRestricted ->") && hub.contains("batteryUnrestricted ->"))
    }

    @Test
    fun `battery card and dump card moved whole into the destination`() {
        val src = code(boosterSource)
        val dest = bodyOf(src, "fun BantuanDestination() {")
        assertTrue(dest.contains("bantuanPage = BANTUAN_PAGE_HUB"))
        assertTrue(dest.contains("R.string.cd_back"))
        assertTrue(dest.contains("if (page == BANTUAN_PAGE_BATTERY) {"))
        listOf(
            "OemAutostartHelper.openAutostartSettings(context)",
            "onRequestBatteryExemption",
            "onOpenAppInfo",
            "R.string.battery_status_unrestricted",
            "R.string.battery_restricted_notice",
            "R.string.battery_recents_note"
        ).forEach { assertTrue("kartu baterai kehilangan $it", dest.contains(it)) }
        assertTrue("kartu DUMP di cabang lain", dest.indexOf("DumpAccessCard()") > dest.indexOf("} else {"))
    }

    @Test
    fun `page replaces the main content with back and swipe guards`() {
        val src = code(boosterSource)
        assertTrue(src.contains("var bantuanPage by rememberSaveable { mutableIntStateOf(BANTUAN_PAGE_HUB) }"))
        assertTrue(src.contains("BackHandler(enabled = bantuanPage != BANTUAN_PAGE_HUB) { bantuanPage = BANTUAN_PAGE_HUB }"))
        assertTrue(src.contains("} else if (bantuanPage != BANTUAN_PAGE_HUB) {\n        BantuanDestination()\n        } else if (izinPage != IZIN_PAGE_HUB) {\n        IzinDestination()\n        } else {"))
        assertTrue(src.contains("tampilanPage == TAMPILAN_PAGE_HUB && bantuanPage == BANTUAN_PAGE_HUB"))
    }

    @Test
    fun `hub tiles are compact so three fit without clipping or scroll`() {
        val src = code(boosterSource)
        val hub = bodyOf(src, "fun BantuanHub() {")
        assertEquals("ketiga ubin memakai varian padat", 3, Regex("compact = true").findAll(hub).count())
        assertTrue("jarak antar ubin dipadatkan", hub.contains("Arrangement.spacedBy(6.dp)"))
        val tile = bodyOf(src, "internal fun KontrolNavTile(")
        assertTrue(tile.contains("compact: Boolean = false"))
        assertTrue("varian padat memperkecil padding vertikal", tile.contains("if (compact) 8.dp else 16.dp"))
        assertTrue("varian padat memperkecil lencana", tile.contains("if (compact) 40.dp else 52.dp"))
    }

    @Test
    fun `strings exist in both languages`() {
        val keys = listOf(
            "bantuan_battery_title", "bantuan_battery_limited", "bantuan_battery_restricted",
            "bantuan_dump_title", "bantuan_dump_summary", "bantuan_help_summary"
        )
        for (strings in listOf(stringsId, stringsEn)) keys.forEach { assertTrue("string hilang: $it", strings.contains("name=\"$it\"")) }
    }
}
