package com.audioenhancer.booster

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 408 — Uji mesin (R8) di tab Izin. JVM murni: build debug/tes tidak dikaburkan, jadi uji emas HARUS lolos di sini (kalau gagal, harapan
 * di `EngineProbe` yang salah, bukan R8); pada APK rilis, hasil yang sama di perangkat menandakan R8 tidak merusak hitungan itu.
 */
class EngineProbeTest {

    private fun module(relative: String): String {
        val f = listOf(File(relative), File("app/$relative")).first { it.isFile }
        return f.readText()
    }

    private fun code(source: String): String =
        source.replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "").replace(Regex("//[^\n]*"), "")

    private val probeSource: String by lazy { code(module("src/main/java/com/audioenhancer/booster/EngineProbe.kt")) }
    private val dashboardSource: String by lazy { code(module("src/main/java/com/audioenhancer/booster/PermissionDashboard.kt")) }

    @Test
    fun `golden math checks pass on the unobfuscated test build`() {
        val results = EngineProbe.runPure()
        assertEquals(
            listOf(EngineProbeId.MATH_LABELS, EngineProbeId.MATH_CURVES, EngineProbeId.MATH_GUARDS, EngineProbeId.SCHEDULE),
            results.map { it.id }
        )
        results.forEach { assertEquals("${it.id}: ${it.detail}", EngineProbeStatus.PASS, it.status) }
    }

    @Test
    fun `tests run unobfuscated so R8 mode would be reported as a warning`() {
        assertFalse(EngineProbe.isObfuscated())
    }

    @Test
    fun `summary counts and report format are stable`() {
        val results = listOf(
            EngineProbeResult(EngineProbeId.COMPONENTS, EngineProbeStatus.PASS, "12/12"),
            EngineProbeResult(EngineProbeId.NAMED_CLASSES, EngineProbeStatus.FAIL, "ScheduleWorker renamed to a.b"),
            EngineProbeResult(EngineProbeId.EFFECTS, EngineProbeStatus.WARN, "4/5 missing=DYNAMICS_PROCESSING"),
            EngineProbeResult(EngineProbeId.SERVICE_STATE, EngineProbeStatus.INFO, "running=false")
        )
        assertEquals(EngineProbeSummary(pass = 1, fail = 1, warn = 1), EngineProbe.summarize(results))
        val report = EngineProbe.formatReport("EngineProbe obfuscated=true", results).lines()
        assertEquals("EngineProbe obfuscated=true", report.first())
        assertEquals("[PASS] COMPONENTS - 12/12", report[1])
        assertEquals("[FAIL] NAMED_CLASSES - ScheduleWorker renamed to a.b", report[2])
        assertEquals(5, report.size)
    }

    @Test
    fun `every check has a title in both languages and a row in the page`() {
        val id = module("src/main/res/values/strings.xml")
        val en = module("src/main/res/values-en/strings.xml")
        EngineProbeId.values().forEach { check ->
            val name = "engine_probe_" + check.name.lowercase()
            assertTrue("string ID hilang: $name", id.contains("name=\"$name\""))
            assertTrue("string EN hilang: $name", en.contains("name=\"$name\""))
            assertTrue("pemetaan judul hilang: ${check.name}", dashboardSource.contains("EngineProbeId.${check.name} -> R.string.$name"))
        }
        listOf("perm_dash_group_engine", "perm_dash_engine_subtitle", "engine_probe_intro", "engine_probe_run", "engine_probe_summary", "engine_probe_copy").forEach {
            assertTrue("string ID hilang: $it", id.contains("name=\"$it\""))
            assertTrue("string EN hilang: $it", en.contains("name=\"$it\""))
        }
    }

    @Test
    fun `probe is read only and uses its own temporary prefs file`() {
        assertTrue(probeSource.contains("getSharedPreferences(PROBE_PREFS"))
        assertTrue("berkas sementara dihapus lagi", probeSource.contains("deleteSharedPreferences(PROBE_PREFS)"))
        assertFalse("tak menyentuh prefs pengguna", probeSource.contains("audio_enhancer_prefs"))
        assertFalse("tak menulis lewat PrefsHelper", Regex("PrefsHelper\\.set").containsMatchIn(probeSource))
        assertFalse("tak menyalakan/menghentikan service", probeSource.contains("startService") || probeSource.contains("startForegroundService") || probeSource.contains("stopService"))
        assertFalse("tak membuat efek audio", Regex("(Equalizer|BassBoost|Virtualizer|LoudnessEnhancer|DynamicsProcessing)\\(").containsMatchIn(probeSource))
    }

    @Test
    fun `engine page runs off the main thread and the Shizuku service stays kept by R8`() {
        val page = dashboardSource.substringAfter("private fun EngineProbePage()").substringBefore("private fun EngineProbeRow(")
        assertTrue(page.contains("withContext(Dispatchers.Default) { EngineProbe.runAll(context) }"))
        assertTrue("Kembali ke hub memakai penangan yang ada", !page.contains("BackHandler"))
        val rules = File("proguard-rules.pro").takeIf { it.isFile } ?: File("app/proguard-rules.pro")
        assertTrue("-keep ShizukuGrantService wajib (dibuat lewat nama)", rules.readText().contains("-keep class com.audioenhancer.booster.ShizukuGrantService"))
    }
}
