package com.audioenhancer.booster

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Kompilasi AOT via Shizuku, pemasang pembaruan `PackageInstaller`, dan aksi ubin Quick Settings. */
class ShizukuInstallerTest {

    private fun readFirst(candidates: List<String>): String {
        val text = candidates.map { File(it) }.firstOrNull { it.isFile }?.readText()
        return checkNotNull(text) { "Berkas tidak ditemukan di: $candidates" }
    }

    private fun module(relative: String): String = readFirst(listOf(relative, "app/$relative"))

    private fun java(name: String): String = module("src/main/java/com/audioenhancer/booster/$name")

    /** Sumber tanpa komentar `//` dan KDoc supaya tes menilai KODE, bukan catatan. */
    private fun code(source: String): String =
        source.replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "").replace(Regex("//[^\n]*"), "")

    @Test
    fun `update installs through a no-dialog session without shizuku`() {
        val installer = code(java("UpdateInstaller.kt"))
        assertTrue(installer.contains("USER_ACTION_NOT_REQUIRED"))
        assertFalse(installer.contains("Shizuku"))
        assertFalse(code(java("BoosterViewModel.kt")).contains("Shizuku"))
        assertTrue(module("src/main/AndroidManifest.xml").contains("UPDATE_PACKAGES_WITHOUT_USER_ACTION"))
        assertTrue(SilentUpdatePolicy.mayInstallNow(uiVisible = true))
        assertFalse(SilentUpdatePolicy.mayInstallNow(uiVisible = false))
    }

    @Test
    fun `main activity accepts the quick settings tile preferences action`() {
        val manifest = module("src/main/AndroidManifest.xml")
        val start = manifest.indexOf("""android:name=".MainActivity"""")
        assertTrue("MainActivity tidak ada di manifest", start >= 0)
        val end = manifest.indexOf("</activity>", start)
        assertTrue(end > start)
        val activity = manifest.substring(start, end)
        assertTrue("SystemUI meluncurkan activity ini: harus exported", activity.contains("""android:exported="true""""))
        assertTrue(activity.contains("android.service.quicksettings.action.QS_TILE_PREFERENCES"))
        val filter = Regex("""<intent-filter>(?:(?!</intent-filter>).)*QS_TILE_PREFERENCES(?:(?!</intent-filter>).)*</intent-filter>""", RegexOption.DOT_MATCHES_ALL)
            .find(activity)
        assertTrue("aksi harus berada dalam intent-filter sendiri", filter != null)
        assertTrue(checkNotNull(filter).value.contains("android.intent.category.DEFAULT"))
        assertTrue("filter peluncur MAIN/LAUNCHER tetap ada", activity.contains("android.intent.category.LAUNCHER"))
    }

    // ---- Batch 380: kompilasi AOT otomatis ----

    @Test
    fun `compile command is fixed and targets this app only`() {
        assertEquals(
            listOf("cmd", "package", "compile", "-m", "speed", "-f", "com.audioenhancer.booster"),
            ProfileCompilePolicy.COMPILE_COMMAND
        )
        assertEquals(ReverbAccessPolicy.APP_PACKAGE, ProfileCompilePolicy.COMPILE_COMMAND.last())
    }

    @Test
    fun `compile is needed once per install time and never for an unreadable time`() {
        assertTrue(ProfileCompilePolicy.needsCompile(1_700_000_000_000L, 0L))
        assertTrue("pemasangan baru (update) harus dikompilasi lagi", ProfileCompilePolicy.needsCompile(1_700_000_999_000L, 1_700_000_000_000L))
        assertFalse(ProfileCompilePolicy.needsCompile(1_700_000_000_000L, 1_700_000_000_000L))
        assertFalse("waktu tak terbaca: jangan bertindak", ProfileCompilePolicy.needsCompile(0L, 0L))
        assertFalse(ProfileCompilePolicy.needsCompile(-1L, 0L))
    }

    @Test
    fun `compile waits for a hidden ui and restart also waits for silence`() {
        assertTrue(ProfileCompilePolicy.mayCompileNow(uiVisible = false))
        assertFalse(ProfileCompilePolicy.mayCompileNow(uiVisible = true))
        assertTrue(ProfileCompilePolicy.mayRestartNow(uiVisible = false, playbackActive = false))
        assertFalse(ProfileCompilePolicy.mayRestartNow(uiVisible = true, playbackActive = false))
        assertFalse("audio diputar: jangan memutus efek", ProfileCompilePolicy.mayRestartNow(uiVisible = false, playbackActive = true))
        assertFalse(ProfileCompilePolicy.mayRestartNow(uiVisible = true, playbackActive = true))
    }

    @Test
    fun `compile succeeds only on exit zero without failure traces`() {
        assertTrue(ProfileCompilePolicy.compileSucceeded(0, "Success"))
        assertTrue(ProfileCompilePolicy.compileSucceeded(0, ""))
        assertFalse(ProfileCompilePolicy.compileSucceeded(0, "Failure"))
        assertFalse(ProfileCompilePolicy.compileSucceeded(0, "Error: Could not find package"))
        assertFalse(ProfileCompilePolicy.compileSucceeded(-1, "Success"))
        assertFalse(ProfileCompilePolicy.compileSucceeded(255, ""))
    }

    @Test
    fun `compile timings stay sane and the prefs file is separate`() {
        assertTrue(ProfileCompilePolicy.SETTLE_MS in 10_000L..120_000L)
        assertTrue(ProfileCompilePolicy.COMPILE_TIMEOUT_MS >= 120_000L)
        assertTrue("jeda hening harus melewati celah antarlagu", ProfileCompilePolicy.RESTART_QUIET_MS >= 10_000L)
        assertEquals("speed", ProfileCompilePolicy.FILTER)
        assertFalse("prefs kompilasi bukan prefs pengaturan user", ProfileCompilePolicy.PREFS_NAME == "audio_enhancer_prefs")
    }

    @Test
    fun `shell service compiles through a fixed no argument transaction`() {
        val src = code(java("ShizukuGrant.kt"))
        val service = src.substring(src.indexOf("class ShizukuGrantService"), src.indexOf("internal object ShizukuGrant "))
        val branch = service.substring(service.indexOf("CODE_COMPILE ->"), service.indexOf("CODE_DESTROY ->"))
        assertTrue(branch.contains("runCommand(ProfileCompilePolicy.COMPILE_COMMAND)"))
        assertFalse("kompilasi tak boleh membaca argumen dari pemanggil", branch.contains("data.read"))
    }

    @Test
    fun `compile runner never prompts and reuses the same user service identity`() {
        val src = code(java("ShizukuInstaller.kt"))
        val runner = src.substring(src.indexOf("suspend fun compileSelf"), src.indexOf("fun readyWithoutPrompt"))
        assertTrue(runner.contains("readyWithoutPrompt()"))
        assertFalse("jalur otomatis: tanpa dialog izin", runner.contains("requestPermission"))
        assertTrue(runner.contains("userServiceArgs(app)"))
        assertTrue(runner.contains("unbind(args, connected.connection)"))
    }

    @Test
    fun `scheduler is installed at process start and is event driven`() {
        assertTrue(code(java("AudioEnhancerApp.kt")).contains("ProfileCompileScheduler.start(this)"))
        val src = code(java("ShizukuInstaller.kt"))
        val scheduler = src.substring(src.indexOf("internal object ProfileCompileScheduler"))
        assertFalse("tanpa polling", scheduler.contains("while (") || scheduler.contains("Timer"))
        assertFalse(scheduler.contains("System.exit"))
        assertFalse(scheduler.contains("GlobalScope") || scheduler.contains("runBlocking"))
        assertTrue("mulai ulang proses lewat killProcess (service START_STICKY dihidupkan sistem)", scheduler.contains("android.os.Process.killProcess"))
        assertTrue(scheduler.contains("registerActivityLifecycleCallbacks"))
        assertTrue(scheduler.contains("registerAudioPlaybackCallback"))
        assertTrue("jeda hening lewat satu postDelayed, bukan loop", scheduler.contains("postDelayed(restartRunnable"))
        assertTrue(
            "catat selesai SEBELUM restart agar tak berulang",
            scheduler.indexOf(".putLong(ProfileCompilePolicy.KEY_DONE_INSTALL_TIME") in 0 until scheduler.indexOf("main.post { beginRestartWait() }")
        )
    }
}
