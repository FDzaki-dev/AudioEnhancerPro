package com.audioenhancer.booster

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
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
    fun `probe leaves user settings alone and uses its own temporary prefs file`() {
        assertTrue(probeSource.contains("getSharedPreferences(PROBE_PREFS"))
        assertTrue("berkas sementara dihapus lagi", probeSource.contains("deleteSharedPreferences(PROBE_PREFS)"))
        assertFalse("tak menyentuh prefs pengguna", probeSource.contains("audio_enhancer_prefs"))
        assertFalse("tak menulis lewat PrefsHelper", Regex("PrefsHelper\\.set").containsMatchIn(probeSource))
        assertFalse("tak menyalakan/menghentikan service", probeSource.contains("startService") || probeSource.contains("startForegroundService") || probeSource.contains("stopService"))
    }

    @Test
    fun `live effects use an empty session at lowest priority and are never enabled and always released`() {
        val body = probeSource.substringAfter("private fun effectsLiveResult(").substringBefore("private class ProbeConnection")
        assertTrue("sesi kosong baru, bukan sesi 0/pemutar", body.contains("generateAudioSessionId()"))
        assertTrue(probeSource.contains("private const val LIVE_PRIORITY = 0"))
        assertFalse("tak memakai prioritas efek mesin", probeSource.contains("EFFECT_PRIORITY"))
        assertFalse("tak ada efek di sesi 0", Regex("(Equalizer|BassBoost|Virtualizer)\\(\\s*\\w+\\s*,\\s*0\\s*\\)").containsMatchIn(body))
        assertFalse("efek uji tak pernah dinyalakan", Regex("setEnabled\\(\\s*true|\\benabled\\s*=\\s*true").containsMatchIn(probeSource))
        val release = body.substringAfter("private fun createAndRelease(").substringBefore("}\n    }\n")
        assertTrue("pelepasan di finally", release.contains("finally") && release.contains("release()"))
        listOf("Equalizer(", "BassBoost(", "Virtualizer(", "LoudnessEnhancer(", "DynamicsProcessing(").forEach {
            assertTrue("jenis efek $it diuji", body.contains(it))
        }
        assertTrue("Dynamics Processing hanya di API 28+", body.contains("SDK_INT >= Build.VERSION_CODES.P"))
    }

    @Test
    fun `Shizuku probe binds its own separate service and only sends a rejected transaction`() {
        val body = probeSource.substringAfter("private fun shizukuProbe(")
        assertTrue("tag layanan uji sendiri", body.contains(".tag(PROBE_TAG)") && body.contains(".processNameSuffix(PROBE_PROCESS_SUFFIX)"))
        assertFalse("tak berbagi proses dgn izin DUMP/pasang senyap", probeSource.contains("ReverbAccessPolicy.SERVICE_TAG") || probeSource.contains("ReverbAccessPolicy.PROCESS_SUFFIX"))
        assertTrue(body.contains(".version(ReverbAccessPolicy.SERVICE_VERSION)"))
        assertTrue("dilepas dgn remove=true di finally", body.contains("finally") && body.contains("unbindUserService(args, connection, true)"))
        assertTrue("hanya CODE_GRANT dgn token salah", body.contains("ShizukuGrantService.CODE_GRANT") && body.contains("writeInterfaceToken(WRONG_TOKEN)"))
        listOf("CODE_REVOKE", "CODE_INSTALL", "CODE_COMPILE", "CODE_DESTROY", "requestPermission").forEach {
            assertFalse("tak boleh memakai $it", probeSource.contains(it))
        }
        assertNotEquals("token salah wajib beda dari token layanan", ShizukuGrantService.DESCRIPTOR, EngineProbe.WRONG_TOKEN)
    }

    @Test
    fun `only shell and root count as a valid Shizuku server uid`() {
        assertTrue(EngineProbe.isShellUid(2000))
        assertTrue(EngineProbe.isShellUid(0))
        assertFalse(EngineProbe.isShellUid(10_123))
        assertFalse(EngineProbe.isShellUid(1000))
    }

    @Test
    fun `engine page runs off the main thread and the Shizuku service stays kept by R8`() {
        val page = dashboardSource.substringAfter("private fun EngineProbePage()").substringBefore("private fun EngineProbeRow(")
        assertTrue(page.contains("withContext(Dispatchers.IO) { EngineProbe.runAll(context) }"))
        assertTrue("Kembali ke hub memakai penangan yang ada", !page.contains("BackHandler"))
        val rules = File("proguard-rules.pro").takeIf { it.isFile } ?: File("app/proguard-rules.pro")
        assertTrue("-keep ShizukuGrantService wajib (dibuat lewat nama)", rules.readText().contains("-keep class com.audioenhancer.booster.ShizukuGrantService"))
    }
}
