package com.audioenhancer.booster

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 420 (Aurora Borealis Fase 5, siklus 4 fase warna TANPA timer; keputusan user "Option 3 tanpa timer"): logika fase murni
 * ([BorealPhaseCycle]) + penjaga sumber (palet spesifikasi, pengkabelan tema/relief/Activity, larangan timer/polling/animasi).
 */
class BorealPhaseTest {

    private fun read(rel: String): String = checkNotNull(
        listOf("src/main/java/com/audioenhancer/booster/$rel", "app/src/main/java/com/audioenhancer/booster/$rel")
            .map { File(it) }.firstOrNull { it.isFile }?.readText()
    ) { "$rel tidak ditemukan" }

    private fun code(text: String): String = text.lines().joinToString("\n") { it.substringBefore("//") }

    private fun bodyOf(source: String, marker: String): String {
        val start = source.indexOf(marker)
        assertTrue("$marker tidak ditemukan", start >= 0)
        val end = source.indexOf("\n}\n", start)
        assertTrue("penutup $marker tidak ditemukan", end > start)
        return source.substring(start, end)
    }

    @Test
    fun `fase maju satu langkah melingkar dan menormalkan nilai liar`() {
        assertEquals(4, BorealPhaseCycle.COUNT)
        assertEquals(1, BorealPhaseCycle.next(0))
        assertEquals(2, BorealPhaseCycle.next(1))
        assertEquals(3, BorealPhaseCycle.next(2))
        assertEquals("setelah Fase 4 kembali ke Fase 1 (indeks 0)", 0, BorealPhaseCycle.next(3))
        assertEquals(1, BorealPhaseCycle.next(4))
        assertEquals("nilai negatif dinormalkan", 0, BorealPhaseCycle.next(-1))
    }

    @Test
    fun `terkunci hanya saat animasi sistem mati atau hemat baterai`() {
        assertFalse(BorealPhaseCycle.isLocked(1f, false))
        assertFalse(BorealPhaseCycle.isLocked(0.5f, false))
        assertTrue(BorealPhaseCycle.isLocked(0f, false))
        assertTrue(BorealPhaseCycle.isLocked(1f, true))
        assertTrue(BorealPhaseCycle.isLocked(0f, true))
    }

    @Test
    fun `palet keempat fase persis spesifikasi dan fase nol tetap identik dgn tema lama`() {
        val theme = code(read("Theme.kt"))
        val palette = theme.substringAfter("private val BorealPhaseAccents: List<Triple<Color, Color, Color>> = listOf(").substringBefore("\n)\n")
        val expected = listOf(
            "Triple(BorealAccent, BorealSecondary, BorealTertiary)",
            "Triple(Color(0xFF00D9F5), Color(0xFF38BDF8), Color(0xFF818CF8))",
            "Triple(Color(0xFFA855F7), Color(0xFF00D9F5), Color(0xFFEC4899))",
            "Triple(Color(0xFFF472B6), Color(0xFF00F5A0), Color(0xFF8B5CF6))"
        )
        expected.forEachIndexed { index, line -> assertTrue("fase $index berubah dari spesifikasi", palette.contains(line)) }
        assertTrue("urutan fase = urutan spesifikasi", expected.map { palette.indexOf(it) } == expected.map { palette.indexOf(it) }.sorted())
        assertTrue("fase 0 = objek lama apa adanya (tanpa salinan)", theme.contains("if (it == 0) BorealSkeuTokens else buildBorealSkeuTokens(it)"))
        assertTrue("fase 0 = skema lama apa adanya", theme.contains("if (it == 0) BorealDarkColors else buildBorealColors(it)"))
    }

    @Test
    fun `tema relief dan activity mengkabel fase tanpa timer`() {
        val theme = code(read("Theme.kt"))
        val fn = bodyOf(theme, "fun AudioEnhancerTheme(")
        assertTrue("fase hanya dibaca tema Aurora Borealis", fn.contains("val phase = if (themeStyle == AppThemeStyle.AURORA_BOREALIS) auroraPhase else 0"))
        assertTrue(fn.contains("rememberReliefTokens(themeStyle, phase)"))
        val relief = code(read("ReliefEngine.kt"))
        assertTrue(relief.contains("reliefTokensFrom(BorealBackground, borealPhaseAccent(auroraPhase))"))
        assertTrue(relief.contains("remember(style, auroraPhase)"))
        val main = code(read("MainActivity.kt"))
        assertTrue(main.contains("auroraPhase = viewModel.auroraPhase"))
        assertTrue(main.contains("viewModel.onUiStarted(auroraPhaseLocked())"))
        assertTrue("rotasi layar bukan UI terlihat lagi", main.contains("viewModel.onUiStopped(isChangingConfigurations)"))
        val lock = bodyOf(main, "private fun auroraPhaseLocked()")
        assertTrue(lock.contains("Settings.Global.ANIMATOR_DURATION_SCALE") && lock.contains("isPowerSaveMode"))
        val vm = code(read("BoosterViewModel.kt"))
        val started = bodyOf(vm, "fun onUiStarted(").substringBefore("\n    }\n") // satu fungsi
        assertTrue("B421: maju ke fase terpilih berikutnya", started.contains("BorealPhaseMask.next(auroraPhase, auroraPhaseMask)"))
        assertTrue("terkunci = fase terpilih pertama (default Fase 0)", started.contains("auroraPhase = BorealPhaseMask.first(auroraPhaseMask)"))
    }

    @Test
    fun `siklus fase tidak memakai timer polling atau animasi`() {
        val theme = code(read("Theme.kt"))
        val phaseCode = theme.substringAfter("internal object BorealPhaseCycle {").substringBefore("internal fun borealColorsFor(")
        val vm = code(read("BoosterViewModel.kt"))
        val vmPhase = vm.substringAfter("var auroraPhase by mutableIntStateOf(0); private set").substringBefore("\n    }\n\n    fun onUiStarted(") 
        val main = code(read("MainActivity.kt"))
        val mainPhase = main.substringAfter("private fun auroraPhaseLocked()").substringBefore("override fun onResume()")
        listOf(phaseCode, vmPhase, mainPhase).forEach { part ->
            listOf("LaunchedEffect", "delay(", "Handler", "postDelayed", "Timer", "InfiniteTransition", "animate", "withFrameNanos", "while (true)", "Thread.sleep").forEach {
                assertFalse("siklus warna tanpa timer: dilarang $it", part.contains(it))
            }
        }
    }
}
