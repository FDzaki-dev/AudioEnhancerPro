package com.audioenhancer.booster

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** Batch 240 — bagian murni ekspor log debug (nama file + susunan laporan). Proses `logcat` & MediaStore tak bisa dites di JVM. */
class DebugLogFormatTest {

    @Test
    fun `file name follows the aep_debug timestamp pattern`() {
        val name = DebugLogFormat.fileName(1_700_000_000_000L)
        assertTrue("nama tak sesuai pola: $name", Regex("""aep_debug_\d{8}_\d{6}\.txt""").matches(name))
    }

    @Test
    fun `file name never collides with crash log names`() {
        assertFalse(DebugLogFormat.fileName(0L).startsWith("crash_"))
    }

    @Test
    fun `report starts with the header lines in order`() {
        val report = DebugLogFormat.buildReport(listOf("H1", "H2"), listOf("a"), maxLines = 10)
        val lines = report.lines()
        assertEquals("H1", lines[0])
        assertEquals("H2", lines[1])
    }

    @Test
    fun `report keeps every line when under the cap`() {
        val report = DebugLogFormat.buildReport(listOf("H"), listOf("l1", "l2", "l3"), maxLines = 10)
        assertTrue(report.contains("(3 baris terakhir)"))
        assertTrue(report.contains("l1") && report.contains("l2") && report.contains("l3"))
    }

    @Test
    fun `report keeps only the newest lines when over the cap`() {
        val report = DebugLogFormat.buildReport(listOf("H"), listOf("old1", "old2", "new1", "new2"), maxLines = 2)
        assertFalse(report.contains("old1"))
        assertFalse(report.contains("old2"))
        assertTrue(report.contains("new1"))
        assertTrue(report.contains("new2"))
        assertTrue(report.contains("(2 baris terakhir)"))
    }

    @Test
    fun `empty logcat is explained instead of leaving a blank file`() {
        val report = DebugLogFormat.buildReport(listOf("H"), emptyList(), maxLines = 10)
        assertTrue(report.contains("kosong"))
        assertTrue(report.contains("(0 baris terakhir)"))
    }

    @Test
    fun `line cap is large enough for a gapless test but bounded`() {
        // Batch 243: 3000 baris hanya ±15 siklus serah-terima (±1 menit geser video) -> ambang bawah dinaikkan.
        assertTrue(DebugLogExporter.MAX_LINES >= 8_000)
        assertTrue(DebugLogExporter.MAX_LINES <= 10_000)
    }

    @Test
    fun `debug log status states in Settings survive rotation`() {
        val relative = "src/main/java/com/audioenhancer/booster/SettingsScreen.kt"
        val candidates = listOf(File(relative), File("app/$relative"))
        val file = checkNotNull(candidates.firstOrNull { it.isFile }) {
            "Berkas tidak ditemukan: $relative (dicari di ${candidates.map { it.absolutePath }})"
        }
        val src = file.readText()
        listOf("debugLogStatus", "debugLogStatusIsError").forEach { name ->
            val saveable = Regex("""var\s+$name\s+by\s+rememberSaveable\s*\{""").containsMatchIn(src)
            assertTrue("State `$name` harus rememberSaveable agar tahan rotasi", saveable)
        }
    }

    @Test
    fun `visualizer capture flood is noise`() {
        assertTrue(DebugLogFormat.isNoise("10-28 07:46:10.026 D/AudioEffect(24162): command() 0xb400007c1c2127b0, cmdCode = 65536"))
        assertTrue(DebugLogFormat.isNoise("10-28 07:49:35.076 D/AudioEffect( 9903): commandExecuted(): 0xb400007c1c214370, cmdCode = 5"))
    }

    @Test
    fun `effect creation and handoff lines are never noise`() {
        assertFalse(DebugLogFormat.isNoise("10-28 07:48:18.262 D/AudioEffect(24162): set() 0xb400007c1c228e20 OK effect: DynamicsProcessing id: 47139 status 0 enabled 0 pid 24162"))
        assertFalse(DebugLogFormat.isNoise("10-28 07:49:11.968 W/AudioEnhancerService( 9903): EffectRebind[playback-start]: efek diserahterimakan tanpa celah; serah-terima 126 ms"))
        assertFalse(DebugLogFormat.isNoise("10-28 07:48:18.273 W/AudioEnhancerService(24162): retryControlAcquisition(): recreate effect yang CONTROL_LOST/FAILED"))
        assertFalse(DebugLogFormat.isNoise("10-28 07:49:11.642 D/AudioEffect( 9903): setParameter(): 0xb400007c1c2171b0, param: 85, param2: -1"))
    }

    @Test
    fun `window and touch noise is dropped`() {
        assertTrue(DebugLogFormat.isNoise("10-28 07:48:18.145 I/VRI[MainActivity](24162): enqueueInputEvent: event = MotionEvent { action=ACTION_DOWN, x[0]=682.5 }"))
        assertTrue(DebugLogFormat.isNoise("10-28 07:48:15.832 I/DecorView(24162): dispatchKeyEvent:KeyEvent { action=ACTION_UP }"))
        assertTrue(DebugLogFormat.isNoise("10-28 07:48:15.841 D/InsetsController(24162): hide(ime(), fromIme=false)"))
    }

    @Test
    fun `crash lines are never noise`() {
        assertFalse(DebugLogFormat.isNoise("10-28 07:50:00.000 E/AndroidRuntime(9903): FATAL EXCEPTION: main"))
    }

    @Test
    fun `lines without the logcat time prefix are kept`() {
        assertFalse(DebugLogFormat.isNoise("--------- beginning of main"))
        assertFalse(DebugLogFormat.isNoise(""))
    }

    @Test
    fun `guard parameter read chatter is noise`() {
        assertTrue(DebugLogFormat.isNoise("10-28 03:55:01.559 D/AudioEffect(24162): getParameter: param: 1, param2: -1"))
        assertTrue(DebugLogFormat.isNoise("10-28 08:03:40.577 D/AudioEffect(16993): getParameter: param: 2, param2: 4"))
        assertTrue(DebugLogFormat.isNoise("10-28 07:49:35.100 D/AudioEffect( 9903): getParameter: param: 0, param2: -1"))
    }

    @Test
    fun `guard verdict and parameter writes stay when parameter reads are dropped`() {
        assertFalse(DebugLogFormat.isNoise("10-28 03:55:01.571 I/AudioEnhancerService(24162): EffectGuard[playback]: efek sehat (bass=ENABLED virt=ENABLED eq=ENABLED loud=ENABLED dyn=FAILED)"))
        assertFalse(DebugLogFormat.isNoise("10-28 07:48:18.262 D/AudioEffect(24162): setParameter(): 0xb400007c1c228e20, param: 48, param2: -1"))
        assertFalse(DebugLogFormat.isNoise("10-28 08:02:54.098 D/AudioEffect(16993): controlStatusChanged 0xb400007c1c2024b0 control 0 callback 0xb400007acc240810"))
    }

    /** Batch 266 — daftar efek tersedia (jawaban "Environmental Reverb ada di device ini?"). */
    private val envReverb = DebugLogFormat.EffectInfo("c2e5d5f0-94bd-4763-9cac-4e234d06839e", "aaaa0000-0000-0000-0000-000000000001", "Auxiliary", "Env Reverb", "NXP Software Ltd.")
    private val presetReverb = DebugLogFormat.EffectInfo("47382d60-ddd8-11db-bf3a-0002a5d5c51b", "bbbb0000-0000-0000-0000-000000000002", "Insert", "Insert Preset Reverb", "NXP Software Ltd.")
    private val vendor = DebugLogFormat.EffectInfo("11111111-2222-3333-4444-555555555555", "cccc0000-0000-0000-0000-000000000003", "Insert", "Vendor FX", "Vendor")

    @Test
    fun `known effect types are labeled case-insensitively and unknown types are not guessed`() {
        assertEquals(DebugLogFormat.ENVIRONMENTAL_REVERB, DebugLogFormat.effectTypeLabel("C2E5D5F0-94BD-4763-9CAC-4E234D06839E"))
        assertEquals("Preset Reverb", DebugLogFormat.effectTypeLabel(" 47382d60-ddd8-11db-bf3a-0002a5d5c51b "))
        assertEquals(DebugLogFormat.UNKNOWN_EFFECT_TYPE, DebugLogFormat.effectTypeLabel("11111111-2222-3333-4444-555555555555"))
        assertEquals(DebugLogFormat.UNKNOWN_EFFECT_TYPE, DebugLogFormat.effectTypeLabel(""))
    }

    @Test
    fun `effects section lists every effect with raw uuids and reports environmental reverb as available`() {
        val section = DebugLogFormat.buildEffectsSection(listOf(presetReverb, envReverb, vendor), null)
        assertTrue(section.startsWith("---- efek audio tersedia (AudioEffect.queryEffects, 3 efek) ----"))
        assertTrue(section.contains("Environmental Reverb tersedia: ya (1 entri)"))
        assertTrue(section.contains("type=c2e5d5f0-94bd-4763-9cac-4e234d06839e | uuid=aaaa0000-0000-0000-0000-000000000001"))
        assertTrue(section.contains("tipe tak dikenal | Vendor FX | mode=Insert | implementor=Vendor | type=11111111-2222-3333-4444-555555555555"))
        assertEquals(3, section.lines().count { it.contains(" | mode=") })
    }

    @Test
    fun `effects section says environmental reverb is absent when the device does not report it`() {
        val section = DebugLogFormat.buildEffectsSection(listOf(presetReverb), null)
        assertTrue(section.contains("Environmental Reverb tersedia: TIDAK"))
        assertTrue(section.contains("ringkasan: Preset Reverb x1"))
    }

    @Test
    fun `effects section reports failure and null results instead of failing`() {
        assertTrue(DebugLogFormat.buildEffectsSection(null, "SecurityException: x").contains("(gagal dibaca: SecurityException: x)"))
        assertTrue(DebugLogFormat.buildEffectsSection(null, null).contains("queryEffects mengembalikan null"))
        assertTrue(DebugLogFormat.buildEffectsSection(emptyList(), null).contains("ringkasan: (kosong)"))
    }

    @Test
    fun `effects section keeps all effects up to the cap and says how many were left out`() {
        val many = (1..305).map { DebugLogFormat.EffectInfo("11111111-2222-3333-4444-555555555555", "u$it", "Insert", "FX$it", "V") }
        val section = DebugLogFormat.buildEffectsSection(many, null)
        assertEquals(300, section.lines().count { it.contains(" | mode=") })
        assertTrue(section.contains("(5 efek lain tak ditampilkan)"))
    }

    @Test
    fun `profile section prints raw verifier code, apk entries and oat files sorted by path`() {
        val section = DebugLogFormat.buildProfileSection(
            DebugLogFormat.ProfileInfo(
                processAgeSeconds = 83,
                verifier = DebugLogFormat.verifierLabel(1, true, false),
                apkProfileBytes = 12_345,
                apkProfileMetaBytes = 678,
                oatFiles = mapOf("arm64/base.vdex" to 3L, "arm64/base.odex" to 9_000_000L)
            )
        )
        assertTrue(section.startsWith("---- profil kompilasi (ProfileVerifier, isi APK, berkas oat) ----"))
        assertTrue(section.contains("umur proses: 83 dtk"))
        assertTrue(section.contains("ProfileVerifier: kode=1 compiledWithProfile=true enqueuedForCompilation=false"))
        assertTrue(section.contains("APK assets/dexopt/baseline.prof: 12345 byte"))
        assertTrue(section.contains("APK assets/dexopt/baseline.profm: 678 byte"))
        assertTrue(section.indexOf("oat/arm64/base.odex: 9000000 byte") in 0 until section.indexOf("oat/arm64/base.vdex: 3 byte"))
    }

    @Test
    fun `profile section reports missing entries, empty or unreadable oat and verifier failure instead of failing`() {
        val missing = DebugLogFormat.buildProfileSection(
            DebugLogFormat.ProfileInfo(5, "gagal: TimeoutException: ", -1, -1, null)
        )
        assertTrue(missing.contains("ProfileVerifier: gagal: TimeoutException: "))
        assertTrue(missing.contains("APK assets/dexopt/baseline.prof: TIDAK ADA / tak terbaca"))
        assertTrue(missing.contains("APK assets/dexopt/baseline.profm: TIDAK ADA / tak terbaca"))
        assertTrue(missing.contains("oat: (folder tak ada atau tak terbaca)"))
        val empty = DebugLogFormat.buildProfileSection(DebugLogFormat.ProfileInfo(5, "x", 0, 0, emptyMap()))
        assertTrue(empty.contains("APK assets/dexopt/baseline.prof: 0 byte"))
        assertTrue(empty.contains("oat: (folder kosong)"))
        assertEquals("kode=262144 compiledWithProfile=false enqueuedForCompilation=false", DebugLogFormat.verifierLabel(262_144, false, false))
    }

    @Test
    fun `lifecycle and spectrum gating lines are never noise`() {
        assertFalse(DebugLogFormat.isNoise("10-28 08:02:26.500 I/MainActivity(16993): LIFECYCLE ui aktif=false"))
        assertFalse(DebugLogFormat.isNoise("10-28 08:02:26.766 I/AudioEnhancerService(16993): Spektrum dijeda: UI tidak membaca > 3 dtk (hemat baterai)"))
    }

    /** Batch 317 — blok galat -3 (bentuk persis log v315/v316, pid 12175, 07:16:48). Indeks: 0 gema JNI, 1 D/AudioEffect Destructor, 2 gema JAVA,
     *  3 "tidak tersedia", 4 RuntimeException, 5-7 baris `at`, 8 penanda EffectRebind (hanya bila [withVerdict]). */
    private fun failureBlock(
        pid: String = "12175",
        name: String = "Equalizer",
        unavailable: String = "$name tidak tersedia di device ini",
        type: String = "0bed4300-ddd6-11db-8f34-0002a5d5c51b",
        code: String = "-3",
        withVerdict: Boolean = true
    ): List<String> = buildList {
        add("11-13 07:16:48.631 E/AudioEffects-JNI($pid): AudioEffect initCheck failed $code")
        add("11-13 07:16:48.631 D/AudioEffect($pid): Destructor 0xb400007967618650")
        add("11-13 07:16:48.632 E/AudioEffect-JAVA($pid): Error code $code when initializing AudioEffect.")
        add("11-13 07:16:48.632 E/AudioEnhancerService($pid): $unavailable")
        add("11-13 07:16:48.632 E/AudioEnhancerService($pid): java.lang.RuntimeException: Cannot initialize effect engine for type: $type Error: $code")
        add("11-13 07:16:48.632 E/AudioEnhancerService($pid): \tat android.media.audiofx.AudioEffect.<init>(AudioEffect.java:555)")
        add("11-13 07:16:48.632 E/AudioEnhancerService($pid): \tat android.media.audiofx.Equalizer.<init>(Equalizer.java:139)")
        add("11-13 07:16:48.632 E/AudioEnhancerService($pid): \tat com.android.internal.os.ZygoteInit.main(ZygoteInit.java:1024)")
        if (withVerdict) add("11-13 07:16:48.632 W/AudioEnhancerService($pid): EffectRebind: $name baru gagal dibuat, efek lama dipertahankan")
    }

    @Test
    fun `handled effect failure keeps only the raw exception line and the rebind verdict`() {
        val block = failureBlock()
        val lines = listOf("before") + block + listOf("after")
        assertEquals(listOf("before", block[1], block[4], block[8], "after"), DebugLogFormat.dropHandledEffectFailures(lines))
    }

    @Test
    fun `failure without a rebind verdict is a real failure and stays complete`() {
        val lines = listOf("before") + failureBlock(withVerdict = false) + listOf("after")
        assertEquals(lines, DebugLogFormat.dropHandledEffectFailures(lines))
    }

    @Test
    fun `other error codes stay complete even with a rebind verdict`() {
        val lines = failureBlock(code = "-5")
        assertEquals(lines, DebugLogFormat.dropHandledEffectFailures(lines))
    }

    @Test
    fun `four consecutive handled failures shrink to four raw exceptions and four verdicts`() {
        val lines = listOf(
            failureBlock(pid = " 7315", name = "BassBoost"),
            failureBlock(pid = " 7315", name = "Virtualizer"),
            failureBlock(pid = " 7315", name = "LoudnessEnhancer"),
            failureBlock(pid = " 7315", name = "DynamicsProcessing", unavailable = "DynamicsProcessing (master limiter) tidak tersedia di device ini")
        ).flatten()
        val result = DebugLogFormat.dropHandledEffectFailures(lines)
        assertEquals(4, result.count { it.contains("RuntimeException: Cannot initialize effect engine") })
        assertEquals(4, result.count { it.contains("baru gagal dibuat, efek lama dipertahankan") })
        assertEquals(4, result.count { it.contains("D/AudioEffect(") })
        assertEquals(0, result.count { it.contains("tidak tersedia") || it.contains("\tat ") || it.contains("initCheck failed") || it.contains("Error code -3") })
        assertEquals(12, result.size)
    }

    @Test
    fun `lines of another process are never dropped`() {
        val other = "11-13 07:16:48.631 E/AudioEffects-JNI( 999): AudioEffect initCheck failed -3"
        val result = DebugLogFormat.dropHandledEffectFailures(listOf(other) + failureBlock())
        assertTrue(other in result)
        assertEquals(1, result.count { it.contains("initCheck failed") })
    }

    @Test
    fun `an unrelated exception with stack frames is untouched`() {
        val lines = listOf(
            "11-13 07:00:00.000 E/AudioEnhancerService(12175): Gagal release Equalizer lama setelah serah-terima efek",
            "11-13 07:00:00.001 E/AudioEnhancerService(12175): java.lang.IllegalStateException: x",
            "11-13 07:00:00.002 E/AudioEnhancerService(12175): \tat a.b.C.d(C.java:1)",
            "11-13 07:00:00.003 W/AudioEnhancerService(12175): EffectRebind: Equalizer baru gagal dibuat, efek lama dipertahankan"
        )
        assertEquals(lines, DebugLogFormat.dropHandledEffectFailures(lines))
    }

    @Test
    fun `a block whose unavailable line names another effect is untouched`() {
        val lines = failureBlock(name = "Equalizer", unavailable = "Virtualizer tidak tersedia di device ini")
        assertEquals(lines, DebugLogFormat.dropHandledEffectFailures(lines))
    }

    @Test
    fun `report compacts handled failures before applying the line cap`() {
        val lines = listOf("old1", "old2") + failureBlock() + listOf("new1")
        val report = DebugLogFormat.buildReport(listOf("H"), lines, maxLines = 6)
        assertTrue(report.contains("old1"))
        assertTrue(report.contains("(6 baris terakhir)"))
        assertFalse(report.contains("\tat "))
    }

    @Test
    fun `logs without handled failures are returned unchanged`() {
        val lines = listOf("a", "11-13 07:00:00.000 I/AudioEnhancerService(1): ok")
        assertSame(lines, DebugLogFormat.dropHandledEffectFailures(lines))
    }

    // ---- Batch 327: penampung log berjalan ----

    private val early = "11-14 17:31:50.100 I/AudioEnhancerService(11391): Pemutaran awal disemai: [1/2] pemutar=[7]"
    private val late = "11-14 17:32:34.091 I/MainActivity(11391): LIFECYCLE ui aktif=true"

    @Test
    fun `empty ring leaves the logcat lines untouched`() {
        val primary = listOf("--------- beginning of main", late)
        assertSame(primary, DebugLogFormat.mergeLogLines(primary, emptyList()))
    }

    @Test
    fun `merge restores lines the system buffer already dropped and keeps chronological order`() {
        val merged = DebugLogFormat.mergeLogLines(listOf("--------- beginning of main", late), listOf(early, late))
        assertEquals(listOf("--------- beginning of main", early, late), merged)
    }

    @Test
    fun `merge drops duplicates and buffer markers coming from the ring`() {
        val merged = DebugLogFormat.mergeLogLines(listOf(early, late), listOf("--------- beginning of system", early, late, early))
        assertEquals(listOf(early, late), merged)
    }

    @Test
    fun `timestamp check separates log lines from buffer markers`() {
        assertTrue(DebugLogFormat.hasTimestamp(early))
        assertFalse(DebugLogFormat.hasTimestamp("--------- beginning of main"))
        assertFalse(DebugLogFormat.hasTimestamp(""))
    }

    @Test
    fun `service starts the ring first in onCreate and stops it in onDestroy and export merges it`() {
        val rel = "src/main/java/com/audioenhancer/booster"
        fun read(name: String) = checkNotNull(listOf("$rel/$name", "app/$rel/$name").map { File(it) }.firstOrNull { it.isFile }?.readText()) { "$name tidak ditemukan" }
        val service = read("AudioEnhancerService.kt").replace(Regex("//[^\n]*"), "")
        val export = read("DebugLogExporter.kt").replace(Regex("//[^\n]*"), "")
        assertTrue(Regex("""override fun onCreate\(\) \{\s*super\.onCreate\(\)\s*DebugLogRing\.start\(\)""").containsMatchIn(service))
        assertTrue(Regex("""DebugLogRing\.stop\(\)\s*super\.onDestroy\(\)""").containsMatchIn(service))
        assertTrue(export.contains("DebugLogFormat.mergeLogLines(readOwnLogcat(), DebugLogRing.snapshot())"))
    }

    // ---- Batch 329: bagian memori & frame ----

    @Test
    fun `memory section prints heap pss gc and average rates since process start`() {
        val text = DebugLogFormat.buildMemorySection(
            DebugLogFormat.MemoryInfo(
                processAgeSeconds = 600,
                javaHeapUsedKb = 20_000,
                javaHeapMaxKb = 256_000,
                nativeHeapKb = 9_000,
                pss = mapOf("summary.java-heap" to "31000", "summary.total-pss" to "150000"),
                gc = mapOf("art.gc.gc-count" to "30", "art.gc.bytes-allocated" to "614400000", "art.gc.gc-time" to "")
            )
        )
        assertTrue(text.contains("umur proses 600 dtk"))
        assertTrue(text.contains("terpakai 20000 KB dari maks 256000 KB"))
        assertTrue(text.contains("summary.java-heap=31000"))
        assertTrue(text.contains("gc-time=?"))
        assertTrue(text.contains("laju GC: 3 per menit"))
        assertTrue(text.contains("laju alokasi: 1000 KB/dtk"))
    }

    @Test
    fun `memory section reports a failed read and never divides by a zero age`() {
        assertTrue(DebugLogFormat.buildMemorySection(null).contains("(gagal dibaca)"))
        assertEquals(0L, DebugLogFormat.ratePerSecond(1_000, 0))
        assertEquals(0L, DebugLogFormat.ratePerSecond(1_000, -5))
        assertEquals(10L, DebugLogFormat.ratePerSecond(1_000, 100))
    }

    @Test
    fun `export puts memory and frame sections before the long audio dumps`() {
        val rel = "src/main/java/com/audioenhancer/booster/DebugLogExporter.kt"
        val src = checkNotNull(listOf(rel, "app/$rel").map { File(it) }.firstOrNull { it.isFile }?.readText()) { "DebugLogExporter.kt tidak ditemukan" }
        val order = listOf("readMemorySection() +", "readFrameSection() +", "readAudioPathSnapshot(context)").map { src.indexOf(it) }
        assertTrue(order.all { it >= 0 })
        assertEquals(order.sorted(), order)
    }

    // ---- Batch 331: ringkasan frame UI ----

    @Test
    fun `percentile picks the nearest rank and tolerates empty input`() {
        assertEquals(0L, DebugLogFormat.percentile(emptyList(), 95))
        val sorted = (1L..100L).toList()
        assertEquals(50L, DebugLogFormat.percentile(sorted, 50))
        assertEquals(95L, DebugLogFormat.percentile(sorted, 95))
        assertEquals(100L, DebugLogFormat.percentile(sorted, 100))
    }

    @Test
    fun `frame section splits touch frames from idle frames and uses fixed thresholds`() {
        val ms = 1_000_000L
        val frames = listOf(
            DebugLogFormat.FrameSample(10 * ms, 4 * ms, 3 * ms, 100 * ms, 0, false),
            DebugLogFormat.FrameSample(50 * ms, 2 * ms, 40 * ms, 100 * ms, 0, true),
            DebugLogFormat.FrameSample(20 * ms, 2 * ms, 12 * ms, 100 * ms, 0, true),
            DebugLogFormat.FrameSample(12 * ms, 2 * ms, 2 * ms, 0, 0, false)
        )
        val text = DebugLogFormat.buildFrameSection(frames, "SPACE", 120f)
        assertTrue(text.contains("4 frame terakhir; tema=SPACE; layar 120 Hz"))
        assertTrue(text.contains("disentuh/scroll (<= 1,5 dtk sejak sentuhan): 2 frame"))
        assertTrue(text.contains("diam: 2 frame"))
        assertTrue(text.contains(">16,7ms: 2 (100%), >33,3ms: 1 (50%)"))
        assertTrue(text.contains("jank berbasis tenggat: 0 dari 4"))
    }

    @Test
    fun `frame section works without label and refresh rate`() {
        val text = DebugLogFormat.buildFrameSection(listOf(DebugLogFormat.FrameSample(1_000_000, 1_000_000, 1_000_000, 0)))
        assertTrue(text.contains("tema=?; layar ? Hz"))
        assertTrue(text.contains("diam: 1 frame"))
        assertTrue(text.contains("disentuh/scroll (<= 1,5 dtk sejak sentuhan): 0 frame"))
    }

    @Test
    fun `frame section explains an empty buffer`() {
        assertTrue(DebugLogFormat.buildFrameSection(emptyList()).contains("belum ada frame"))
    }

    @Test
    fun `main activity attaches frame metrics on start and detaches on stop`() {
        val rel = "src/main/java/com/audioenhancer/booster/MainActivity.kt"
        val src = checkNotNull(listOf(rel, "app/$rel").map { File(it) }.firstOrNull { it.isFile }?.readText()) { "MainActivity.kt tidak ditemukan" }
        assertTrue(src.contains("FrameStats.attach(window)"))
        assertTrue(src.contains("FrameStats.detach(window, frameListener)"))
        assertTrue(src.indexOf("FrameStats.attach(window)") < src.indexOf("FrameStats.detach(window, frameListener)"))
    }

    @Test
    fun `frame section reports frame intervals ignores idle gaps and lists stage p99`() {
        val ms = 1_000_000L
        val frames = listOf(0L, 10 * ms, 20 * ms, 60 * ms, 2_000 * ms).map {
            DebugLogFormat.FrameSample(8 * ms, 1 * ms, 5 * ms, 0, it, true, layoutNs = 2 * ms, syncNs = 3 * ms, cmdNs = 4 * ms)
        }
        val text = DebugLogFormat.buildFrameSection(frames, "SPACE", 120f)
        assertTrue(text.contains("selang ms p50=10.0"))
        assertTrue(text.contains("> 1,5x p50: 1 (33%)"))
        assertTrue(text.contains("tahap p99 ms: layout=2.0 gambar=1.0 sync/unggah=3.0 perintah=4.0 gpu=5.0"))
    }

    // ---- Batch 334: CPU proses per thread ----

    @Test
    fun `thread stat parser reads name and cpu even when the name holds spaces and brackets`() {
        val line = "4242 (Binder:42_1 (x)) S 1 2 3 4 5 6 7 8 9 10 150 50 0 0 20 0 1 0"
        assertEquals("Binder:42_1 (x)" to 2_000L, DebugLogFormat.parseThreadStat(line))
        assertEquals(null, DebugLogFormat.parseThreadStat("garbage"))
        assertEquals(null, DebugLogFormat.parseThreadStat("1 (a) S 1 2"))
    }

    @Test
    fun `cpu section sums threads by name sorts them and prints the average percentage`() {
        val text = DebugLogFormat.buildCpuSection(
            processCpuMs = 6_000,
            ageSeconds = 600,
            threads = listOf("RenderThread" to 3_000L, "boomly-logring" to 500L, "Binder" to 100L, "Binder" to 200L)
        )
        assertTrue(text.contains("umur proses 600 dtk"))
        assertTrue(text.contains("6000 ms = 1.0% dari satu inti"))
        assertTrue(text.contains("RenderThread x1: 3000; boomly-logring x1: 500; Binder x2: 300"))
    }

    @Test
    fun `cpu section reports a failed read and a zero age`() {
        assertTrue(DebugLogFormat.buildCpuSection(null, 0, emptyList()).contains("(gagal dibaca)"))
        assertTrue(DebugLogFormat.buildCpuSection(100, 0, emptyList()).contains("= 0.0% dari satu inti"))
    }

    // ---- Batch 335: perburuan bug (DebugLogRing, CrashLogger, BoosterViewModel, ekspor) ----

    @Test
    fun `ring gate ignores a second start while running`() {
        val gate = RingGeneration()
        assertTrue(gate.begin() == 1)
        assertTrue("start ganda harus diabaikan", gate.begin() == null)
        assertTrue(gate.isCurrent(1))
    }

    @Test
    fun `ring gate cancels the generation on stop even before the thread registered its process`() {
        val gate = RingGeneration()
        val generation = checkNotNull(gate.begin())
        gate.end()
        assertFalse("thread lama tak boleh lagi mendaftar proses / menulis baris", gate.isCurrent(generation))
    }

    @Test
    fun `ring gate allows an immediate restart while the old thread is still exiting`() {
        val gate = RingGeneration()
        val old = checkNotNull(gate.begin())
        gate.end()
        val fresh = checkNotNull(gate.begin())
        assertTrue("generasi baru harus lebih besar", fresh > old)
        assertTrue(gate.isCurrent(fresh))
        assertFalse(gate.isCurrent(old))
    }

    @Test
    fun `ring gate lets an old thread finish without stopping the new generation`() {
        val gate = RingGeneration()
        val old = checkNotNull(gate.begin())
        gate.end()
        val fresh = checkNotNull(gate.begin())
        gate.finished(old)
        assertTrue(gate.isCurrent(fresh))
        assertTrue("generasi baru masih berjalan, start ganda tetap diabaikan", gate.begin() == null)
    }

    @Test
    fun `ring gate allows a new start after the reader ended on its own`() {
        val gate = RingGeneration()
        val generation = checkNotNull(gate.begin())
        gate.finished(generation)
        assertFalse(gate.isCurrent(generation))
        assertTrue(gate.begin() != null)
    }

    @Test
    fun `crash handler forwards to the system handler even when the log write throws an Error`() {
        val src = bugHuntSource("CrashLogger.kt")
        val install = src.substring(src.indexOf("fun install("), src.indexOf("private fun buildLogContent("))
        assertTrue(install.contains("catch (_: Throwable)"))
        assertFalse("Exception saja melewatkan OutOfMemoryError/StackOverflowError", install.contains("catch (_: Exception)"))
        assertTrue(install.indexOf("catch (_: Throwable)") < install.indexOf("previousHandler?.uncaughtException(thread, throwable)"))
        val mediaStore = src.substring(src.indexOf("private fun writeCrashLogMediaStore("), src.indexOf("private fun writeCrashLogLegacy("))
        assertTrue("baris MediaStore kosong dibuang bila tulis gagal", mediaStore.contains("if (!written && resolver.delete(uri, null, null)"))
    }

    @Test
    fun `view model unbinds on cleared even when the connection never reached connected`() {
        val src = bugHuntSource("BoosterViewModel.kt")
        val cleared = src.substring(src.indexOf("override fun onCleared()"))
        assertTrue(cleared.contains("if (bindRequested)"))
        assertTrue(cleared.contains("unbindService(connection)"))
        assertTrue("unbindService yang tak terdaftar tak boleh membuat crash", cleared.contains("catch (e: IllegalArgumentException)"))
        val attempt = src.substring(src.indexOf("fun attemptBindService()"), src.indexOf("fun setBass("))
        assertTrue(attempt.indexOf("bindRequested = true") in 0 until attempt.indexOf("ctx.bindService("))
    }

    @Test
    fun `explicit update actions rethrow cancellation instead of reporting a failure`() {
        val src = bugHuntSource("BoosterViewModel.kt")
        for (marker in listOf("fun downloadAndInstallUpdate()", "fun checkForUpdateManually()")) {
            val body = src.substring(src.indexOf(marker)).substringBefore("\n    }\n")
            val cancel = body.indexOf("catch (e: CancellationException)")
            assertTrue("$marker: pembatalan harus dilempar ulang", cancel >= 0)
            assertTrue("$marker: cabang pembatalan harus SEBELUM catch Exception", cancel < body.indexOf("catch (_: Exception)"))
        }
    }

    @Test
    fun `export and frame stats release what they acquired when a step fails`() {
        val src = bugHuntSource("DebugLogExporter.kt")
        val export = src.substring(src.indexOf("fun export("), src.indexOf("private fun readAvailableEffects("))
        assertTrue(export.contains("if (!written) discardEntry(resolver, uri)"))
        assertTrue("HandlerThread dikembalikan bila pemasangan listener gagal", src.contains("if (counted) releaseThread()"))
    }

    private fun bugHuntSource(name: String): String {
        val rel = "src/main/java/com/audioenhancer/booster/$name"
        val text = checkNotNull(listOf(rel, "app/$rel").map { File(it) }.firstOrNull { it.isFile }?.readText()) { "$name tidak ditemukan" }
        return text.replace(Regex("//[^\n]*"), "")
    }

    @Test
    fun `ring restarts from the last kept line instead of replaying the buffer`() {
        assertEquals(listOf("logcat", "-v", "time"), DebugLogFormat.logcatCommand(null))
        assertEquals(listOf("logcat", "-v", "time"), DebugLogFormat.logcatCommand("--------- beginning of main"))
        assertEquals(
            listOf("logcat", "-v", "time", "-T", "12-26 16:42:01.123"),
            DebugLogFormat.logcatCommand("12-26 16:42:01.123 I/Tag( 1): pesan")
        )
    }
}
