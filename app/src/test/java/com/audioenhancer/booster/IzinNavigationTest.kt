package com.audioenhancer.booster

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 403 — tab Izin TIDAK boleh gulir vertikal (lanjutan B399-B402): tab hanya 3 ubin padat (Izin inti / opsional / otomatis);
 * isi kelompok dipindah UTUH ke halaman penuh `IzinDestination`. JVM murni: tes teks sumber untuk kontrak yang tak terlihat kompiler.
 */
class IzinNavigationTest {

    private fun module(relative: String): String {
        val f = listOf(File(relative), File("app/$relative")).first { it.isFile }
        return f.readText()
    }

    private val boosterSource: String by lazy { module("src/main/java/com/audioenhancer/booster/BoosterScreen.kt") }
    private val dashboardSource: String by lazy { module("src/main/java/com/audioenhancer/booster/PermissionDashboard.kt") }

    private fun code(source: String): String =
        source.replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "").replace(Regex("//[^\n]*"), "")

    @Test
    fun `hub shows exactly four compact tiles that open the pages`() {
        val src = code(dashboardSource)
        val hub = src.substringAfter("else -> {\n            val (coreReady, coreTotal)").substringBefore("private fun PermissionRow(")
        assertEquals("3 ubin izin + 1 ubin Uji mesin (B408)", 4, Regex("KontrolNavTile\\(").findAll(hub).count())
        assertEquals("semua ubin memakai varian padat", 4, Regex("compact = true").findAll(hub).count())
        assertTrue(hub.contains("onOpenPage(IZIN_PAGE_CORE)"))
        assertTrue(hub.contains("onOpenPage(IZIN_PAGE_OPTIONAL)"))
        assertTrue(hub.contains("onOpenPage(IZIN_PAGE_AUTO)"))
        assertTrue(hub.contains("onOpenPage(IZIN_PAGE_ENGINE)"))
        assertTrue("jarak antar-ubin padat", hub.contains("Arrangement.spacedBy(8.dp)"))
        assertFalse("hub tak boleh memuat kartu izin", hub.contains("PermissionRow("))
        assertFalse("hub tak boleh memuat kartu", hub.contains("SkeuCard"))
    }

    @Test
    fun `group cards moved whole into their pages`() {
        val src = code(dashboardSource)
        val core = src.substringAfter("IZIN_PAGE_CORE -> {").substringBefore("IZIN_PAGE_OPTIONAL -> {")
        val optional = src.substringAfter("IZIN_PAGE_OPTIONAL -> {").substringBefore("IZIN_PAGE_AUTO -> {")
        val auto = src.substringAfter("IZIN_PAGE_AUTO -> {").substringBefore("else -> {")
        listOf("perm_notif_title", "perm_battery_title", "battery_restricted_notice", "battery_restricted_button").forEach {
            assertTrue("halaman inti kehilangan $it", core.contains(it))
        }
        listOf("perm_dump_title", "perm_record_title", "perm_install_title").forEach {
            assertTrue("halaman opsional kehilangan $it", optional.contains(it))
        }
        listOf("perm_auto_title", "perm_exact_alarm_note", "perm_action_app_info").forEach {
            assertTrue("halaman otomatis kehilangan $it", auto.contains(it))
        }
    }

    @Test
    fun `page replaces the main content with back and swipe guards`() {
        val src = code(boosterSource)
        assertTrue(src.contains("var izinPage by rememberSaveable { mutableIntStateOf(IZIN_PAGE_HUB) }"))
        assertTrue(src.contains("BackHandler(enabled = izinPage != IZIN_PAGE_HUB) { izinPage = IZIN_PAGE_HUB }"))
        assertTrue(src.contains("} else if (izinPage != IZIN_PAGE_HUB) {\n        IzinDestination()\n        } else {"))
        assertTrue(src.contains("bantuanPage == BANTUAN_PAGE_HUB && izinPage == IZIN_PAGE_HUB"))
        val tab = src.substringAfter("fun TabPageContent(page: Int) {")
        assertTrue("tab Izin = hub", tab.contains("page = IZIN_PAGE_HUB"))
        assertTrue(src.contains("internal fun KontrolNavTile("))
    }

    @Test
    fun `listener lifecycle and page constants stay intact`() {
        val src = code(dashboardSource)
        assertTrue(src.contains("ShizukuGrant.start(context)"))
        assertTrue(src.contains("ShizukuGrant.stop()"))
        listOf("IZIN_PAGE_HUB = 0", "IZIN_PAGE_CORE = 1", "IZIN_PAGE_OPTIONAL = 2", "IZIN_PAGE_AUTO = 3", "IZIN_PAGE_ENGINE = 4").forEach {
            assertTrue("konstanta hilang: $it", src.contains(it))
        }
    }
}
