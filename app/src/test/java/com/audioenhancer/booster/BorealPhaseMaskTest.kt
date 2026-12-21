package com.audioenhancer.booster

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 421: pilihan manual fase warna Aurora Borealis (kunci 1 fase / pilih beberapa) = bitmask murni [BorealPhaseMask] + penjaga sumber
 * (prefs, ViewModel, hub Tampilan hanya tema Aurora Borealis, layar tujuan, string ID/EN).
 */
class BorealPhaseMaskTest {

    private fun read(rel: String): String = checkNotNull(
        listOf("src/main/$rel", "app/src/main/$rel").map { File(it) }.firstOrNull { it.isFile }?.readText()
    ) { "$rel tidak ditemukan" }

    private fun code(text: String): String = text.lines().joinToString("\n") { it.substringBefore("//") }

    private val kt = "java/com/audioenhancer/booster/"

    @Test
    fun `mask is normalized and never empty`() {
        assertEquals(BorealPhaseMask.ALL, BorealPhaseMask.normalize(0))
        assertEquals("bit di luar 4 fase dibuang", BorealPhaseMask.ALL, BorealPhaseMask.normalize(0b10000))
        assertEquals(0b0101, BorealPhaseMask.normalize(0b0101))
        assertEquals(0b0001, BorealPhaseMask.normalize(0b110001))
    }

    @Test
    fun `contains count and first follow the bits`() {
        assertTrue(BorealPhaseMask.contains(0b0100, 2))
        assertFalse(BorealPhaseMask.contains(0b0100, 1))
        assertEquals(4, BorealPhaseMask.count(BorealPhaseMask.ALL))
        assertEquals(1, BorealPhaseMask.count(0b1000))
        assertEquals(0, BorealPhaseMask.first(BorealPhaseMask.ALL))
        assertEquals(2, BorealPhaseMask.first(0b1100))
    }

    @Test
    fun `toggle flips one phase but the last one cannot be switched off`() {
        assertEquals(0b1101, BorealPhaseMask.toggle(BorealPhaseMask.ALL, 1))
        assertEquals(0b0101, BorealPhaseMask.toggle(0b0100, 0))
        assertEquals("fase terakhir tak bisa dimatikan", 0b0100, BorealPhaseMask.toggle(0b0100, 2))
        assertEquals(BorealPhaseMask.ALL, BorealPhaseMask.toggle(0b1110, 0))
    }

    @Test
    fun `next skips phases that are off and a single phase stays locked`() {
        assertEquals(1, BorealPhaseMask.next(0, BorealPhaseMask.ALL))
        assertEquals(0, BorealPhaseMask.next(3, BorealPhaseMask.ALL))
        assertEquals(1, BorealPhaseMask.next(0, 0b1010))
        assertEquals(3, BorealPhaseMask.next(1, 0b1010))
        assertEquals(1, BorealPhaseMask.next(3, 0b1010))
        assertEquals("terkunci di Fase 3", 2, BorealPhaseMask.next(2, 0b0100))
        assertEquals("terkunci di Fase 1", 0, BorealPhaseMask.next(0, 0b0001))
    }

    @Test
    fun `prefs store the mask normalized under its own key`() {
        val prefs = code(read(kt + "PrefsHelper.kt"))
        assertTrue(prefs.contains("KEY_AURORA_PHASE_MASK = \"aurora_phase_mask\""))
        assertTrue("default = semua fase", prefs.contains("getInt(KEY_AURORA_PHASE_MASK, BorealPhaseMask.ALL)"))
        assertTrue("dinormalkan saat dibaca dan ditulis", prefs.split("BorealPhaseMask.normalize(").size - 1 == 2)
    }

    @Test
    fun `view model keeps the mask and a locked start uses the first chosen phase`() {
        val vm = code(read(kt + "BoosterViewModel.kt"))
        assertTrue(vm.contains("var auroraPhaseMask by mutableIntStateOf(PrefsHelper.getAuroraPhaseMask(application)); private set"))
        assertTrue(vm.contains("auroraPhase = BorealPhaseMask.first(auroraPhaseMask)"))
        val toggle = vm.substringAfter("fun toggleAuroraPhase(phase: Int) {").substringBefore("\n    }\n")
        assertTrue("disimpan ke prefs", toggle.contains("PrefsHelper.setAuroraPhaseMask(getApplication(), mask)"))
        assertTrue("fase baru dinyalakan langsung dipratinjau", toggle.contains("if (BorealPhaseMask.contains(mask, phase)) phase"))
    }

    @Test
    fun `hub shows the phase tile only for Aurora Borealis and opens its own destination`() {
        val screen = code(read(kt + "BoosterScreen.kt"))
        val hub = screen.substringAfter("fun TampilanHub() {").substringBefore("\n    }\n")
        assertTrue(hub.contains("if (appThemeStyleKey == PrefsHelper.APP_THEME_AURORA_BOREALIS) {"))
        assertTrue(hub.contains("tampilanPage = TAMPILAN_PAGE_AURORA"))
        assertTrue(screen.contains("private const val TAMPILAN_PAGE_AURORA = 2"))
        val tampilanDest = screen.substringAfter("fun TampilanDestination() {").substringBefore("\n    }\n")
        assertTrue("cabang Aurora di dalam TampilanDestination (rantai halaman utama tak berubah)", tampilanDest.contains("if (tampilanPage == TAMPILAN_PAGE_AURORA) {") && tampilanDest.contains("AuroraPhaseDestination()"))
        val dest = screen.substringAfter("fun AuroraPhaseDestination() {").substringBefore("\n    }\n")
        assertTrue("4 ubin fase", dest.contains("repeat(BorealPhaseCycle.COUNT) { phase ->"))
        assertTrue(dest.contains("SkeuSwitch(checked = on, onCheckedChange = null)"))
        assertTrue(dest.contains("onAuroraPhaseToggle(phase)"))
        assertTrue("tombol kembali ke hub", dest.contains("tampilanPage = TAMPILAN_PAGE_HUB"))
        val main = code(read(kt + "MainActivity.kt"))
        assertTrue(main.contains("auroraPhaseMask = viewModel.auroraPhaseMask") && main.contains("onAuroraPhaseToggle = { viewModel.toggleAuroraPhase(it) }"))
    }

    @Test
    fun `strings exist in both languages and phase names are not translated`() {
        val id = read("res/values/strings.xml")
        val en = read("res/values-en/strings.xml")
        listOf("aurora_phase_title", "aurora_phase_hint", "aurora_phase_nav_all", "aurora_phase_nav_multi", "aurora_phase_nav_locked",
            "aurora_phase_0_desc", "aurora_phase_1_desc", "aurora_phase_2_desc", "aurora_phase_3_desc").forEach {
            assertTrue("$it di ID", id.contains("name=\"$it\""))
            assertTrue("$it di EN", en.contains("name=\"$it\""))
        }
        (0..3).forEach { assertTrue(id.contains("name=\"aurora_phase_${it}_name\" translatable=\"false\"")) }
    }
}
