package com.audioenhancer.booster

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 404 — tab Data di Pengaturan TIDAK boleh gulir vertikal (lanjutan B399-B403): tab hanya 3 ubin padat (Cadangkan Preset, Log Debug,
 * Statistik Pemakaian); tiap kartu lama dipindah UTUH ke halaman penuh (`dataPage`). JVM murni: tes teks sumber.
 */
class SettingsDataNavigationTest {

    private fun module(relative: String): String {
        val f = listOf(File(relative), File("app/$relative")).first { it.isFile }
        return f.readText()
    }

    private val settingsSource: String by lazy { module("src/main/java/com/audioenhancer/booster/SettingsScreen.kt") }
    private val stringsId: String by lazy { module("src/main/res/values/strings.xml") }
    private val stringsEn: String by lazy { module("src/main/res/values-en/strings.xml") }

    private fun code(source: String): String =
        source.replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "").replace(Regex("//[^\n]*"), "")

    @Test
    fun `hub has exactly three compact tiles that open the pages`() {
        val src = code(settingsSource)
        val hub = src.substringAfter("DATA_PAGE_STATS -> {").substringAfter("else -> {")
            .substringBefore("private const val SETTINGS_TAB_SWIPE_THRESHOLD_DP")
        assertEquals(3, Regex("KontrolNavTile\\(").findAll(hub).count())
        assertEquals(3, Regex("compact = true").findAll(hub).count())
        listOf("dataPage = DATA_PAGE_BACKUP", "dataPage = DATA_PAGE_DEBUG", "dataPage = DATA_PAGE_STATS").forEach {
            assertTrue("ubin kehilangan $it", hub.contains(it))
        }
        assertFalse("hub tak boleh memuat kartu", hub.contains("SkeuCard"))
    }

    @Test
    fun `cards moved whole into their pages`() {
        val src = code(settingsSource)
        val body = src.substringAfter("when (dataPage) {")
        val backup = body.substringAfter("DATA_PAGE_BACKUP -> {").substringBefore("DATA_PAGE_DEBUG -> {")
        val debug = body.substringAfter("DATA_PAGE_DEBUG -> {").substringBefore("DATA_PAGE_STATS -> {")
        val stats = body.substringAfter("DATA_PAGE_STATS -> {").substringBefore("else -> {")
        listOf("settings_backup_section_desc", "exportLauncher.launch(", "importLauncher.launch(").forEach {
            assertTrue("halaman cadangan kehilangan $it", backup.contains(it))
        }
        listOf("settings_debuglog_desc", "DebugLogExporter.export(context)").forEach {
            assertTrue("halaman log debug kehilangan $it", debug.contains(it))
        }
        listOf("PrefsHelper.resetUsageStats(context)", "AudioEnhancerService.restartSessionClock()", "settings_stats_note").forEach {
            assertTrue("halaman statistik kehilangan $it", stats.contains(it))
        }
    }

    @Test
    fun `page state survives rotation with back guards and scroll safety`() {
        val src = code(settingsSource)
        assertTrue(src.contains("var dataPage by rememberSaveable { mutableIntStateOf(DATA_PAGE_HUB) }"))
        assertTrue(src.contains("BackHandler(enabled = settingsTab == SETTINGS_TAB_LAST_INDEX && dataPage != DATA_PAGE_HUB) { dataPage = DATA_PAGE_HUB }"))
        assertTrue("panah judul menutup halaman dulu", src.contains("dataPage != DATA_PAGE_HUB) dataPage = DATA_PAGE_HUB else onBack()"))
        assertTrue("pindah tab mereset halaman", src.contains("if (settingsTab != SETTINGS_TAB_LAST_INDEX) dataPage = DATA_PAGE_HUB"))
        assertTrue(src.contains(".verticalScroll(tabScroll, enabled = tabScroll.maxValue > 0)"))
        listOf("backupStatus", "backupStatusIsError", "debugLogStatus", "debugLogStatusIsError").forEach {
            assertTrue("$it harus rememberSaveable", Regex("var\\s+$it\\s+by\\s+rememberSaveable\\s*\\{").containsMatchIn(src))
        }
    }

    @Test
    fun `strings exist in both languages`() {
        for (strings in listOf(stringsId, stringsEn)) {
            listOf("settings_data_nav_backup", "settings_data_nav_debuglog").forEach {
                assertTrue("string hilang: $it", strings.contains("name=\"$it\""))
            }
        }
    }
}
