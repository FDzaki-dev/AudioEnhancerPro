package com.audioenhancer.booster

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Batch 240 (request user: "saya orangnya gak suka yang ribet-ribet"): ekspor log debug tanpa adb/PC/izin khusus.
 *
 * Sejak Android 4.1 sebuah aplikasi boleh membaca logcat MILIKNYA SENDIRI tanpa izin `READ_LOGS` (yang terbaca hanya
 * baris dari UID aplikasi ini). Jadi satu tombol di Pengaturan cukup: baca logcat sendiri -> simpan ke
 * `Documents/AudioEnhancerPro/debug/` lewat MediaStore (pola SAMA `CrashLogger`, tanpa izin storage), lalu user
 * mengirim file itu. Folder SENGAJA dipisah dari `.../logs/` milik `CrashLogger`: banner crash membaca folder itu
 * dan akan salah mengira log debug sebagai crash.
 *
 * Gagal aman: semua kegagalan -> `null` (tak melempar), jadi tombol ini tak pernah bisa membuat app crash. Hanya
 * API 29+ (MediaStore `RELATIVE_PATH`); di bawah itu mengembalikan `null` (prioritas proyek = Android 12+).
 */
object DebugLogExporter {
    private const val TAG = "DebugLogExporter"
    private const val APP_FOLDER = "AudioEnhancerPro"
    private const val MAX_FILES = 10
    private const val VERIFIER_TIMEOUT_SECONDS = 3L
    private const val MILLIS_PER_SECOND = 1_000L
    private const val PROFILE_ENTRY = "assets/dexopt/baseline.prof"
    private const val PROFILE_META_ENTRY = "assets/dexopt/baseline.profm"

    /** Jumlah baris BERMAKNA terakhir yang disimpan. Batch 243 (log device ketiga): satu siklus serah-terima efek ±200 baris
     *  (`setParameter():` 63%) -> 3000 baris hanya ±15 siklus (±1 menit geser video) dan penanda awal uji
     *  (`LIFECYCLE ui aktif=false`) bisa terpotong; 10.000 ±50 siklus, berkas ±1 MB (masih mudah dikirim). Batas atas dijaga tes. */
    internal const val MAX_LINES = 10_000

    // Bukan `const val`: bergantung `Environment.DIRECTORY_DOCUMENTS` (field runtime, bukan konstanta kompilasi).
    // MediaStore menormalisasi RELATIVE_PATH dengan trailing slash — WAJIB sama persis agar query prune cocok.
    private val RELATIVE_PATH = "${Environment.DIRECTORY_DOCUMENTS}/$APP_FOLDER/debug/"

    /** Blocking (proses `logcat` + tulis file): panggil dari `Dispatchers.IO`.
     *  Return jalur tampilan file yang tersimpan, atau `null` bila gagal. */
    fun export(context: Context): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return try {
            val now = System.currentTimeMillis()
            val report = DebugLogFormat.buildReport(
                header = buildHeader(now),
                logLines = DebugLogFormat.mergeLogLines(readOwnLogcat(), DebugLogRing.snapshot()), // Batch 327
                maxLines = MAX_LINES
            ) + readAvailableEffects() + readIdleBypassSection(context) + readProfileStatus(context) + readMemorySection() + readCpuSection() + readFrameSection() + readAudioPathSnapshot(context)
            val fileName = DebugLogFormat.fileName(now)
            val resolver = context.contentResolver
            val collection = MediaStore.Files.getContentUri("external")
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                put(MediaStore.MediaColumns.RELATIVE_PATH, RELATIVE_PATH)
            }
            val uri = resolver.insert(collection, values) ?: return null
            // Batch 335: tulis gagal (aliran null / IOException) -> baris MediaStore kosong dibuang, tidak tertinggal berkas 0 byte di Documents.
            var written = false
            try {
                resolver.openOutputStream(uri)?.use {
                    it.write(report.toByteArray(Charsets.UTF_8))
                    written = true
                }
            } finally {
                if (!written) discardEntry(resolver, uri)
            }
            if (!written) return null
            pruneOldFiles(context)
            "${RELATIVE_PATH}$fileName"
        } catch (e: Exception) {
            Log.e(TAG, "Ekspor log debug gagal", e)
            null
        }
    }

    /** Batch 266 (user: "Ada lagi gak konfigurasi audio yang mirip reverb namun belum kepasang?" -> "Mulai dari langkah yang konkrit!!"): daftar SEMUA
     *  efek audio yang dilaporkan device lewat `AudioEffect.queryEffects()` (API publik, TANPA izin khusus, tanpa dump). Dump `audio_flinger` hanya
     *  menampilkan efek yang SEDANG dipakai, jadi tak bisa menjawab apakah efek lain (mis. Environmental Reverb) tersedia di device ini. Gagal aman:
     *  galat -> bagian berisi alasan, laporan tetap terbit. */
    private fun readAvailableEffects(): String = try {
        val infos = android.media.audiofx.AudioEffect.queryEffects()?.map { d ->
            DebugLogFormat.EffectInfo(
                typeUuid = d.type?.toString().orEmpty(),
                uuid = d.uuid?.toString().orEmpty(),
                connectMode = d.connectMode.orEmpty(),
                name = d.name.orEmpty(),
                implementor = d.implementor.orEmpty()
            )
        }
        DebugLogFormat.buildEffectsSection(infos, null)
    } catch (e: Exception) {
        Log.w(TAG, "queryEffects gagal", e)
        DebugLogFormat.buildEffectsSection(null, "${e.javaClass.simpleName}: ${e.message.orEmpty()}")
    }

    /** Batch 309 (request user: pilih "Diagnostik ProfileVerifier di Log Debug" setelah `dumpsys package dexopt` berstatus speed-profile
     *  [reason=cmdline]: dipaksa perintah, belum membuktikan ProfileInstaller memasang Baseline Profile di Android 16): bukti MENTAH dari tiga sisi,
     *  tanpa tafsir: (1) `ProfileVerifier` (kode hasil ProfileInstaller), (2) ukuran entri profil di dalam APK (bukti build AGP/R8 benar-benar
     *  membuat profil), (3) ukuran berkas `oat/` (odex/vdex/art; kecil = hanya diverifikasi, besar = terkompilasi). Gagal aman per bagian:
     *  galat -> teks alasan / `-1` / `null`, laporan tetap terbit (`LinkageError` ikut ditangkap supaya ekspor tak bisa crash). */
    private fun readProfileStatus(context: Context): String {
        val sourceDir = context.applicationInfo.sourceDir
        return DebugLogFormat.buildProfileSection(
            DebugLogFormat.ProfileInfo(
                processAgeSeconds = (android.os.SystemClock.elapsedRealtime() - android.os.Process.getStartElapsedRealtime()) / MILLIS_PER_SECOND,
                verifier = readProfileVerifier(),
                apkProfileBytes = apkEntryBytes(sourceDir, PROFILE_ENTRY),
                apkProfileMetaBytes = apkEntryBytes(sourceDir, PROFILE_META_ENTRY),
                oatFiles = readOatFiles(sourceDir)
            )
        )
    }

    private fun readProfileVerifier(): String = try {
        val status = androidx.profileinstaller.ProfileVerifier.getCompilationStatusAsync()
            .get(VERIFIER_TIMEOUT_SECONDS, java.util.concurrent.TimeUnit.SECONDS)
        DebugLogFormat.verifierLabel(status.profileInstallResultCode, status.isCompiledWithProfile, status.hasProfileEnqueuedForCompilation())
    } catch (e: Exception) {
        Log.w(TAG, "ProfileVerifier gagal", e)
        "gagal: ${e.javaClass.simpleName}: ${e.message.orEmpty()}"
    } catch (e: LinkageError) {
        Log.w(TAG, "ProfileVerifier gagal (LinkageError)", e)
        "gagal: ${e.javaClass.simpleName}: ${e.message.orEmpty()}"
    }

    private fun apkEntryBytes(apkPath: String, entryName: String): Long = try {
        java.util.zip.ZipFile(apkPath).use { zip -> zip.getEntry(entryName)?.size ?: -1L }
    } catch (e: Exception) {
        Log.w(TAG, "Baca entri APK $entryName gagal", e)
        -1L
    }

    /** `oat/` ada di sebelah `base.apk` (`/data/app/.../oat/<isa>/base.odex|vdex|art`). Kunci = jalur relatif terhadap `oat/`. */
    private fun readOatFiles(apkPath: String): Map<String, Long>? = try {
        val oatDir = java.io.File(java.io.File(apkPath).parentFile, "oat")
        if (!oatDir.isDirectory) null else oatDir.walkTopDown().filter { it.isFile }.associate { it.relativeTo(oatDir).path to it.length() }
    } catch (e: Exception) {
        Log.w(TAG, "Baca folder oat gagal", e)
        null
    }

    /** Batch 329 (laporan user: "tab home memory leak sehingga fps drop", tetapi log-log sebelumnya TIDAK memuat satu angka memori/frame pun, jadi tak bisa
     *  dibuktikan atau dibantah): angka mentah proses ini lewat API publik tanpa izin: heap Java/native, PSS ringkas, dan statistik GC ART (jumlah GC,
     *  waktu GC, total byte dialokasikan) + lajunya sejak proses mulai. Kebocoran = heap/PSS naik terus antar ekspor; jank dari alokasi = laju alokasi
     *  dan laju GC tinggi. HANYA saat Ekspor (tanpa biaya baterai); gagal = bagian berisi alasan, laporan tetap terbit. */
    private fun readMemorySection(): String = try {
        val runtime = Runtime.getRuntime()
        val memory = android.os.Debug.MemoryInfo().also { android.os.Debug.getMemoryInfo(it) }
        DebugLogFormat.buildMemorySection(
            DebugLogFormat.MemoryInfo(
                processAgeSeconds = (android.os.SystemClock.elapsedRealtime() - android.os.Process.getStartElapsedRealtime()) / MILLIS_PER_SECOND,
                javaHeapUsedKb = (runtime.totalMemory() - runtime.freeMemory()) / DebugLogFormat.BYTES_PER_KB,
                javaHeapMaxKb = runtime.maxMemory() / DebugLogFormat.BYTES_PER_KB,
                nativeHeapKb = android.os.Debug.getNativeHeapAllocatedSize() / DebugLogFormat.BYTES_PER_KB,
                pss = memory.memoryStats,
                gc = DebugLogFormat.GC_STAT_KEYS.associateWith { android.os.Debug.getRuntimeStat(it).orEmpty() }
            )
        )
    } catch (e: Exception) {
        Log.w(TAG, "Bagian memori gagal", e)
        DebugLogFormat.buildMemorySection(null)
    }

    /** Batch 334 (pertanyaan user: indikasi penyebab baterai boros): CPU NYATA proses Boomly sejak mulai + per-thread (`/proc/self/task/<tid>/stat`, bisa dibaca
     *  proses sendiri tanpa izin). BATAS JUJUR: DSP efek (Bass/Virtualizer/EQ/Loudness/Dynamics) berjalan di proses `audioserver`, BUKAN di sini, jadi
     *  biayanya TIDAK terlihat di angka ini; angka ini hanya menunjukkan apa yang dikerjakan app sendiri (UI, penampung log, guard, pengukur frame). */
    private fun readCpuSection(): String = try {
        val ageSeconds = (android.os.SystemClock.elapsedRealtime() - android.os.Process.getStartElapsedRealtime()) / MILLIS_PER_SECOND
        val threads = ArrayList<Pair<String, Long>>()
        java.io.File("/proc/self/task").listFiles()?.forEach { task ->
            try {
                DebugLogFormat.parseThreadStat(java.io.File(task, "stat").readText())?.let { threads.add(it) }
            } catch (e: Exception) {
                Log.w(TAG, "Thread ${task.name} tak terbaca", e) // thread bisa mati di tengah pembacaan
            }
        }
        DebugLogFormat.buildCpuSection(android.os.Process.getElapsedCpuTime(), ageSeconds, threads)
    } catch (e: Exception) {
        Log.w(TAG, "Bagian CPU gagal", e)
        DebugLogFormat.buildCpuSection(null, 0, emptyList())
    }

    /** Batch 331: `dumpsys meminfo/gfxinfo` (B329) ternyata "Can't find service" bagi aplikasi biasa (SELinux), jadi diganti [FrameStats]: ringkasan
     *  waktu frame nyata UI Boomly (API 31+, tanpa izin) = bukti jank saat scroll. */
    private fun readFrameSection(): String = DebugLogFormat.buildFrameSection(FrameStats.snapshot(), FrameStats.label, FrameStats.refreshHz)

    /** Batch 337 (log v371: tak bisa dibedakan apakah saklar "Hemat baterai saat netral" OFF atau ON-tapi-tak-netral): catat pilihan user, apakah
     *  pengaturan tersimpan netral, dan status NYATA di service ([AudioEnhancerService.mixBypassed]). Hanya membaca prefs, tanpa menyentuh efek. */
    private fun readIdleBypassSection(context: Context): String = try {
        val bass = PrefsHelper.getBass(context)
        val virtualizer = PrefsHelper.getVirtualizer(context)
        val loudness = PrefsHelper.getLoudness(context)
        val compressor = PrefsHelper.getCompressorAmount(context)
        val clarity = PrefsHelper.getClarity(context)
        val outputGain = PrefsHelper.getOutputGain(context) // Batch 340
        val eq = List(IdleBypassPolicy.MAX_EQ_BANDS) { band -> PrefsHelper.getEqualizerBandLevel(context, band, 0) }
        DebugLogFormat.buildIdleBypassSection(
            optedIn = PrefsHelper.getIdleBypass(context),
            neutral = IdleBypassPolicy.isAllNeutral(bass, virtualizer, loudness, compressor, clarity, eq) && outputGain == 0, // Batch 340: sama dengan `idleBypassWanted`
            serviceRunning = AudioEnhancerService.isRunning,
            serviceBypassed = AudioEnhancerService.mixBypassed,
            uiVisible = AudioEnhancerService.uiVisible,
            settings = "bass=$bass virt=$virtualizer loudness=${loudness.toInt()} mB komp=$compressor clarity=$clarity gain keluaran=$outputGain dB pita EQ tak nol=${eq.count { it != 0 }}"
        )
    } catch (e: Exception) {
        Log.w(TAG, "Bagian bypass idle gagal", e)
        DebugLogFormat.buildIdleBypassSection(optedIn = false, neutral = false, serviceRunning = false, serviceBypassed = false, settings = "(gagal dibaca)")
    }

    /** Batch 255 (komplikasi user: efek Boomly tak terdengar walau semua efek "sehat" di log): log aplikasi hanya melihat status efek di sisi
     *  aplikasi, bukan jalur keluaran yang dipilih sistem. Bila izin DUMP ada, tambahkan cuplikan `dumpsys media.audio_flinger` (thread keluaran +
     *  rantai efek + baris track) dan `dumpsys media.audio_policy` (output + flag + efek). Batch 256: TANPA saringan kata kunci (v255 membuang baris
     *  track/efek yang justru dibutuhkan), hanya baris kosong/derau timestamp dibuang dan jumlah baris dibatasi. HANYA saat user menekan Ekspor
     *  (tanpa biaya baterai); tanpa izin = kosong. */
    private fun readAudioPathSnapshot(context: Context): String {
        if (ContextCompat.checkSelfPermission(context, DumpProbe.PERMISSION) != PackageManager.PERMISSION_GRANTED) return ""
        return DebugLogFormat.AUDIO_DUMPS.joinToString("") { dump -> readDump(dump) }
    }

    private fun readDump(dump: DebugLogFormat.AudioDump): String = try {
        val process = ProcessBuilder("dumpsys", dump.service).redirectErrorStream(true).start()
        try {
            val kept = ArrayList<String>()
            var read = 0
            process.inputStream.bufferedReader().use { reader ->
                for (line in reader.lineSequence()) {
                    if (++read > DebugLogFormat.PATH_MAX_READ) break
                    if (DebugLogFormat.isAudioPathLine(line) && kept.size < dump.maxLines) kept.add(line.trimEnd())
                }
            }
            DebugLogFormat.buildAudioPathSection(dump.service, kept, read)
        } finally {
            process.destroy()
        }
    } catch (e: Exception) {
        Log.w(TAG, "Cuplikan ${dump.service} gagal", e)
        DebugLogFormat.buildAudioPathSection(dump.service, emptyList(), 0)
    }

    private fun buildHeader(nowMillis: Long): List<String> = listOf(
        "Boomly debug log",
        "waktu: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.US).format(Date(nowMillis))}",
        "perangkat: ${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE}, API ${Build.VERSION.SDK_INT})",
        "layanan efek: ${if (AudioEnhancerService.isRunning) "aktif" else "mati"}",
        "catatan: baris banjir AudioEffect command()/commandExecuted()/getParameter dan derau UI (VRI, DecorView, dst.) disaring; " +
            "blok galat pembuatan efek -3 yang SUDAH ditangani EffectRebind (efek lama dipertahankan) diringkas: baris RuntimeException mentah " +
            "dan baris EffectRebind tetap, gema framework/baris \"tidak tersedia\"/baris \"at\" dibuang"
    )

    /** `logcat -d` berhenti sendiri setelah mencetak buffer (tak menggantung). Batch 241: TANPA `-t` — penyaringan derau
     *  dilakukan sambil membaca dan hanya [MAX_LINES] baris BERMAKNA terakhir yang disimpan (sebelumnya `-t 3000` dihabiskan
     *  ~92% oleh banjir `AudioEffect command()` capture spektrum, jadi hanya ±3 menit log yang tersisa). */
    private fun readOwnLogcat(): List<String> {
        val process = ProcessBuilder("logcat", "-d", "-v", "time")
            .redirectErrorStream(true)
            .start()
        return try {
            val kept = ArrayDeque<String>()
            process.inputStream.bufferedReader().use { reader ->
                reader.forEachLine { line ->
                    if (!DebugLogFormat.isNoise(line)) {
                        if (kept.size >= MAX_LINES) kept.removeFirst()
                        kept.addLast(line)
                    }
                }
            }
            kept.toList()
        } finally {
            process.destroy()
        }
    }

    /** Batch 335: buang baris MediaStore yang gagal diisi. Gagal membuang hanya dicatat (tak boleh menutupi galat tulis aslinya). */
    private fun discardEntry(resolver: ContentResolver, uri: Uri) {
        try {
            resolver.delete(uri, null, null)
        } catch (e: Exception) {
            Log.w(TAG, "Gagal membuang entri log debug kosong", e)
        }
    }

    /** Simpan MAX_FILES log debug terbaru di folder kita, supaya tak menumpuk (pola SAMA `CrashLogger`).
     *  Dibungkus sendiri: gagal prune TIDAK boleh menggagalkan ekspor yang sudah tersimpan. */
    private fun pruneOldFiles(context: Context) {
        try {
            val resolver = context.contentResolver
            val collection = MediaStore.Files.getContentUri("external")
            val projection = arrayOf(MediaStore.MediaColumns._ID)
            val selection = "${MediaStore.MediaColumns.RELATIVE_PATH} = ?"
            val args = arrayOf(RELATIVE_PATH)
            val sortOrder = "${MediaStore.MediaColumns.DATE_ADDED} DESC"
            resolver.query(collection, projection, selection, args, sortOrder)?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                var index = 0
                while (cursor.moveToNext()) {
                    if (index >= MAX_FILES) {
                        resolver.delete(ContentUris.withAppendedId(collection, cursor.getLong(idCol)), null, null)
                    }
                    index++
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Prune log debug lama gagal (diabaikan)", e)
        }
    }
}

/** Batch 331 (laporan user: fps drop saat tema Space + scroll cepat; `dumpsys gfxinfo` tak bisa dibaca aplikasi): penampung waktu frame NYATA dari
 *  `Window.OnFrameMetricsAvailableListener` (API 31+; di bawahnya tak aktif). Cincin [CAPACITY] frame terakhir (±38 KB), HandlerThread sendiri hanya
 *  selama Activity terlihat (attach di `onStart`, detach di `onStop`), callback ringan (4 angka). Ekspor tepat sesudah scroll cepat = ringkasan
 *  frame scroll. NOT VERIFIED di device. */
internal object FrameStats {
    internal const val CAPACITY = 1_200
    private const val TAG = "FrameStats"
    private val lock = Any()
    private val total = LongArray(CAPACITY)
    private val draw = LongArray(CAPACITY)
    private val gpu = LongArray(CAPACITY)
    private val deadline = LongArray(CAPACITY)
    private val vsync = LongArray(CAPACITY)
    private val layout = LongArray(CAPACITY)
    private val sync = LongArray(CAPACITY)
    private val cmd = LongArray(CAPACITY)
    private val touched = BooleanArray(CAPACITY)
    private val inSheet = BooleanArray(CAPACITY)
    private var next = 0
    private var count = 0
    private var thread: android.os.HandlerThread? = null
    private var attached = 0

    /** Batch 332: tema aktif (diisi MainActivity) dan laju segar layar terakhir, hanya untuk label ekspor. */
    @Volatile var label: String = ""
    @Volatile var refreshHz: Float = 0f

    @Volatile private var lastTouchNs = 0L

    /** Batch 332: dipanggil dari `MainActivity.dispatchTouchEvent` (sentuh/geser); murni menyimpan satu angka. */
    fun noteTouch() {
        lastTouchNs = System.nanoTime()
    }

    @android.annotation.SuppressLint("NewApi") // dipanggil HANYA bila SDK_INT >= S (MainActivity.onStart); GPU_DURATION/DEADLINE = API 31
    fun attach(window: android.view.Window, sheet: Boolean = false): android.view.Window.OnFrameMetricsAvailableListener? {
        var counted = false
        return try {
            val handler = synchronized(lock) {
                val t = thread ?: android.os.HandlerThread("boomly-frames").also { it.start() }
                thread = t
                attached++
                counted = true
                android.os.Handler(t.looper)
            }
            val listener = android.view.Window.OnFrameMetricsAvailableListener { w, metrics, _ ->
                refreshHz = w.decorView.display?.refreshRate ?: refreshHz
                record(
                    metrics.getMetric(android.view.FrameMetrics.TOTAL_DURATION),
                    metrics.getMetric(android.view.FrameMetrics.DRAW_DURATION),
                    metrics.getMetric(android.view.FrameMetrics.GPU_DURATION),
                    metrics.getMetric(android.view.FrameMetrics.DEADLINE),
                    metrics.getMetric(android.view.FrameMetrics.INTENDED_VSYNC_TIMESTAMP),
                    metrics.getMetric(android.view.FrameMetrics.LAYOUT_MEASURE_DURATION),
                    metrics.getMetric(android.view.FrameMetrics.SYNC_DURATION),
                    metrics.getMetric(android.view.FrameMetrics.COMMAND_ISSUE_DURATION),
                    sheet
                )
            }
            window.addOnFrameMetricsAvailableListener(listener, handler)
            listener
        } catch (e: Exception) {
            Log.w(TAG, "Gagal memasang pengukur frame", e)
            // Batch 335: pemasangan gagal SESUDAH hitungan `attached` naik -> kembalikan (tanpa ini HandlerThread "boomly-frames"
            // tertinggal hidup selamanya karena `detach` tak pernah dipanggil untuk listener yang null).
            if (counted) releaseThread()
            null
        }
    }

    fun detach(window: android.view.Window, listener: android.view.Window.OnFrameMetricsAvailableListener?) {
        if (listener == null) return
        try {
            window.removeOnFrameMetricsAvailableListener(listener)
        } catch (e: Exception) {
            Log.w(TAG, "Gagal melepas pengukur frame", e)
        }
        releaseThread()
    }

    private fun releaseThread() {
        synchronized(lock) {
            attached = (attached - 1).coerceAtLeast(0)
            if (attached == 0) {
                thread?.quitSafely()
                thread = null
            }
        }
    }

    @Suppress("LongParameterList")
    private fun record(totalNs: Long, drawNs: Long, gpuNs: Long, deadlineNs: Long, vsyncNs: Long, layoutNs: Long, syncNs: Long, cmdNs: Long, sheet: Boolean) {
        val touching = lastTouchNs != 0L && vsyncNs - lastTouchNs in -DebugLogFormat.TOUCH_WINDOW_NS..DebugLogFormat.TOUCH_WINDOW_NS
        synchronized(lock) {
            total[next] = totalNs
            draw[next] = drawNs
            gpu[next] = gpuNs
            deadline[next] = deadlineNs
            vsync[next] = vsyncNs
            layout[next] = layoutNs
            sync[next] = syncNs
            cmd[next] = cmdNs
            touched[next] = touching
            inSheet[next] = sheet
            next = (next + 1) % CAPACITY
            if (count < CAPACITY) count++
        }
    }

    fun snapshot(): List<DebugLogFormat.FrameSample> = synchronized(lock) {
        val start = if (count < CAPACITY) 0 else next
        List(count) { i ->
            val j = (start + i) % CAPACITY
            DebugLogFormat.FrameSample(total[j], draw[j], gpu[j], deadline[j], vsync[j], touched[j], layout[j], sync[j], cmd[j], inSheet[j])
        }
    }
}

/** Batch 327: penampung log BERJALAN. Buffer logcat sistem ditimpa cepat (log device 17:32: tersisa ±3 dtk dari proses yang sudah hidup ±50 dtk,
 *  saat musik main + UI terbuka: banjir `AudioEffect command()` membuat UID aplikasi paling "cerewet" sehingga barisnya dipangkas lebih dulu),
 *  jadi `logcat -d` saat ekspor kehilangan justru baris awal yang dibutuhkan (OrphanSweep, semai pemutaran, pemindahan sesi). Selagi berjalan (B482: lihat `logRingStop`),
 *  satu proses `logcat -v time` (hanya baris UID aplikasi ini, tanpa izin) dibaca terus di thread daemon; derau disaring SAAT dibaca
 *  ([DebugLogFormat.isNoise]) dan hanya [MAX_LINES] baris bermakna terakhir disimpan di memori. Tak ada berkas, tak ada izin baru; gagal = diam
 *  (ekspor tetap memakai `logcat -d` seperti sebelum B327). Berhenti saat layanan di-destroy, atau oleh `logRingStop` tanpa UI (B482). */
internal object DebugLogRing {
    internal const val MAX_LINES = 4_000
    private const val TAG = "DebugLogRing"
    private val lock = Any()
    private val lines = ArrayDeque<String>()
    private val gate = RingGeneration()
    private var process: Process? = null

    fun start() {
        val (generation, lastLine) = synchronized(lock) { gate.begin()?.let { it to lines.lastOrNull() } } ?: return
        Thread({ pump(generation, lastLine) }, "boomly-logring").also {
            it.isDaemon = true
            it.start()
        }
    }

    fun stop() {
        // Batch 335: `stop` KINI membatalkan generasi, bukan hanya mematikan proses yang sudah tercatat. Sebelumnya (a) stop yang datang
        // sebelum thread sempat mencatat prosesnya meninggalkan proses `logcat` hidup selamanya (dan menghabiskan baterai), (b) start yang
        // datang selagi thread lama belum selesai keluar dianggap "sudah jalan" sehingga penampung log mati sepanjang umur layanan baru.
        val running = synchronized(lock) {
            gate.end()
            process.also { process = null }
        }
        try {
            running?.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "Gagal menghentikan pembaca logcat", e)
        }
    }

    fun snapshot(): List<String> = synchronized(lock) { lines.toList() }

    private fun pump(generation: Int, lastLine: String?) {
        var started: Process? = null
        try {
            val launched = ProcessBuilder(DebugLogFormat.logcatCommand(lastLine)).redirectErrorStream(true).start()
            started = launched
            val current = synchronized(lock) {
                val ok = gate.isCurrent(generation)
                if (ok) process = launched
                ok
            }
            if (!current) return // stop() mendahului: proses yang baru dibuat dimatikan di `finally`
            launched.inputStream.bufferedReader().use { reader ->
                reader.forEachLine { line ->
                    if (DebugLogFormat.hasTimestamp(line) && !DebugLogFormat.isNoise(line)) {
                        synchronized(lock) {
                            if (gate.isCurrent(generation)) {
                                if (lines.size >= MAX_LINES) lines.removeFirst()
                                lines.addLast(line)
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // Batch 485: `stop()` sengaja menutup aliran ini (rutin sejak B482); peringatan hanya untuk henti yang TIDAK diminta.
            if (synchronized(lock) { gate.isCurrent(generation) }) Log.w(TAG, "Pembaca logcat berhenti (ekspor memakai logcat -d saja)", e)
        } finally {
            try {
                started?.destroy()
            } catch (e: Exception) {
                Log.w(TAG, "Gagal menutup pembaca logcat", e)
            }
            synchronized(lock) {
                // Hanya generasi yang MASIH berlaku boleh membersihkan keadaan; thread lama tak boleh menimpa proses milik generasi baru.
                if (gate.isCurrent(generation)) process = null
                gate.finished(generation)
            }
        }
    }
}

/** Batch 335: keadaan murni (tanpa Android, tanpa thread) di balik [DebugLogRing], supaya aturan start/stop bisa dites di JVM. Tiap `begin` memberi nomor
 *  generasi baru; hanya generasi TERBARU yang berlaku. Dipanggil di bawah kunci milik pemanggil (kelas ini sendiri tidak thread-safe). */
internal class RingGeneration {
    private var running = false
    private var generation = 0

    /** Nomor generasi baru bila belum berjalan; `null` bila sudah berjalan (start ganda diabaikan). */
    fun begin(): Int? {
        if (running) return null
        running = true
        generation++
        return generation
    }

    /** Batalkan generasi yang sedang berlaku (idempoten); `begin` berikutnya langsung diizinkan walau thread lama belum selesai keluar. */
    fun end() {
        running = false
        generation++
    }

    fun isCurrent(candidate: Int): Boolean = running && candidate == generation

    /** Thread generasi [candidate] berhenti sendiri (logcat mati): izinkan `begin` lagi, tetapi hanya bila generasi itu MASIH yang berlaku. */
    fun finished(candidate: Int) {
        if (candidate == generation) running = false
    }
}

/** Bagian murni (tanpa Android) supaya bisa dites di JVM. */
internal object DebugLogFormat {

    // Batch 341: dua konstanta ini sebelumnya dideklarasikan di bawah pemakainya (detekt typed PropertyUsedBeforeDeclaration); nilai tak berubah.
    private const val TIMESTAMP_LENGTH = 18
    private const val PERCENT = 100.0

    private const val TS = """^\d\d-\d\d \d\d:\d\d:\d\d\.\d{3} """

    /** Banjir capture Visualizer (`command() ... cmdCode = 65536` ~10x/dtk) dan balasannya `commandExecuted()`.
     *  Batch 242 (log device kedua: `getParameter:` = 884 dari 3000 baris, 29%): +`getParameter: param: X, param2: Y` — gema
     *  baca-ulang parameter oleh Effect Guard (8 baris per pemeriksaan) yang HANYA memuat nomor parameter, tanpa nilai,
     *  jadi nol informasi; hasil pemeriksaannya tetap tercatat di baris `EffectGuard[...]` milik layanan. `setParameter():`
     *  SENGAJA tetap disimpan (bukti penulisan parameter saat serah-terima). */
    private val AUDIO_EFFECT_FLOOD =
        Regex(TS + """[VDIWEF]/AudioEffect\(\s*\d+\): (command\(\)|commandExecuted\(\)|getParameter:)""")

    /** Derau jendela/UI sistem yang tak berguna untuk analisis audio (dan memuat koordinat sentuhan). */
    private val UI_NOISE = Regex(
        TS + """[VDIWEF]/(VRI\[[^\]]*\]|DecorView|InsetsController|ImeTracker|BLASTBufferQueue|""" +
            """os\.SingleLiceFactory|os\.LiceInfo|TranClassInfo|GraphicsEnvironment|WindowOnBackDispatcher)\("""
    )

    /** True untuk baris derau yang dibuang dari laporan; baris lain (efek, serah-terima, crash) selalu dipertahankan. */
    fun isNoise(line: String): Boolean = AUDIO_EFFECT_FLOOD.containsMatchIn(line) || UI_NOISE.containsMatchIn(line)

    private val LINE_TS = Regex(TS)

    /** Batch 327: baris logcat `-v time` selalu berawalan `MM-dd HH:mm:ss.SSS `; penanda buffer ("--------- beginning of ...") tidak. */
    fun hasTimestamp(line: String): Boolean = LINE_TS.containsMatchIn(line)

    /** Batch 482: perintah penampung log; mulai ulang menyambung dari [lastLine] (`-T`) supaya isi buffer lama tak diputar ganda. */
    fun logcatCommand(lastLine: String?): List<String> {
        val base = listOf("logcat", "-v", "time")
        return if (lastLine != null && hasTimestamp(lastLine)) base + listOf("-T", lastLine.substring(0, TIMESTAMP_LENGTH)) else base
    }

    /** Batch 327: gabungan `logcat -d` ([primary]) dan penampung berjalan ([extra]) tanpa baris ganda, urut waktu (stabil: baris sama-milidetik
     *  tetap pada urutan masuknya). [extra] kosong = [primary] dikembalikan APA ADANYA (nol perubahan perilaku). Penanda buffer hanya dari [primary]
     *  dan tetap di atas. Kunci urut = awalan waktu (tanpa tahun): lewat pergantian tahun urutannya bisa tertukar (diterima). */
    fun mergeLogLines(primary: List<String>, extra: List<String>): List<String> {
        if (extra.isEmpty()) return primary
        val seen = HashSet<String>()
        val markers = ArrayList<String>()
        val stamped = ArrayList<String>()
        for (line in primary) {
            if (!hasTimestamp(line)) markers.add(line) else if (seen.add(line)) stamped.add(line)
        }
        for (line in extra) {
            if (hasTimestamp(line) && seen.add(line)) stamped.add(line)
        }
        stamped.sortBy { it.substring(0, TIMESTAMP_LENGTH) }
        return markers + stamped
    }

    /** Batch 317 (request user: pilih "Saring baris E efek -3 di Log Debug" setelah triase v316): saat efek utama pindah ke sesi pemutar yang
     *  sedang memutar, AudioFlinger kadang menolak membuat efek baru (status -3), sehingga satu kegagalan menulis ±17 baris `E`
     *  (gema framework `AudioEffects-JNI` + `AudioEffect-JAVA`, baris "X tidak tersedia di device ini", `RuntimeException`, ±13 baris `at`) padahal
     *  jalur gagal-aman bekerja ("EffectRebind: X baru gagal dibuat, efek lama dipertahankan") dan efek sehat ±1 dtk kemudian (log v315/v316).
     *
     *  Penyaringan BERBASIS BUKTI, bukan tebakan kata kunci: satu blok dibuang HANYA bila tepat sesudahnya (pid sama) ada baris `W` EffectRebind
     *  di atas, DAN blok itu berbentuk persis: [gema framework -3] + ["X tidak tersedia di device ini", X = nama di baris EffectRebind] +
     *  `java.lang.RuntimeException: Cannot initialize effect engine for type: <uuid> Error: -3` + baris `at`. Dibuang: gema framework, baris
     *  "tidak tersedia" (menyesatkan di jalur ini: efeknya ada, hanya gagal pindah), dan baris `at`. DIPERTAHANKAN: baris RuntimeException
     *  MENTAH (tipe efek + kode -3) dan baris EffectRebind. Kegagalan pembuatan di luar jalur ini (mis. efek memang tak ada di device saat
     *  `attachEffects`, kode selain -3, blok yang bentuknya berbeda) TIDAK punya baris EffectRebind -> tetap utuh dengan stacktrace penuh.
     *  Hanya berlaku pada ekspor; logcat sistem dan `CrashLogger` tak disentuh. */
    fun dropHandledEffectFailures(lines: List<String>): List<String> {
        val dropped = HashSet<Int>()
        for (index in lines.indices) {
            val block = handledFailureBlockAt(lines, index) ?: continue
            dropped.addAll(block)
        }
        return if (dropped.isEmpty()) lines else lines.filterIndexed { index, _ -> index !in dropped }
    }

    private const val FAILURE_ECHO_LOOKBACK = 6
    private const val REBIND_KEPT_OLD_HINT = "baru gagal dibuat"
    private const val UNAVAILABLE_SUFFIX = " tidak tersedia di device ini"
    private const val STACK_FRAME_PREFIX = "\tat "

    private val APP_LOG = Regex(TS + """([VDIWEF])/AudioEnhancerService\(\s*(\d+)\): (.*)""")
    private val REBIND_KEPT_OLD = Regex("""EffectRebind: (.+) baru gagal dibuat, efek lama dipertahankan""")
    private val EFFECT_INIT_FAILURE = Regex("""java\.lang\.RuntimeException: Cannot initialize effect engine for type: \S+ Error: -3""")
    private val FRAMEWORK_ECHO = Regex(
        TS + """E/(?:AudioEffects-JNI|AudioEffect-JAVA)\(\s*(\d+)\): """ +
            """(?:AudioEffect initCheck failed -3|Error code -3 when initializing AudioEffect\.)"""
    )

    /** Satu baris log milik layanan ini, dipecah: level (V/D/I/W/E/F), pid (tanpa spasi), pesan. */
    private class AppLog(val level: String, val pid: String, val message: String)

    private fun parseAppLog(line: String): AppLog? {
        val match = APP_LOG.find(line) ?: return null
        return AppLog(match.groupValues[1], match.groupValues[2], match.groupValues[3])
    }

    /** Pesan baris [index] bila itu baris layanan ini dengan [pid] dan [level] yang diminta; selain itu `null`. */
    private fun appMessage(lines: List<String>, index: Int, pid: String, level: String): String? {
        val log = if (index >= 0) parseAppLog(lines[index]) else null
        return if (log != null && log.pid == pid && log.level == level) log.message else null
    }

    /** Indeks baris yang dibuang bila [markerIndex] adalah baris EffectRebind "efek lama dipertahankan" dengan blok galat -3 yang berbentuk
     *  persis seperti di [dropHandledEffectFailures]; `null` (tak ada yang dibuang) untuk baris lain atau bentuk yang berbeda. */
    private fun handledFailureBlockAt(lines: List<String>, markerIndex: Int): List<Int>? {
        if (!lines[markerIndex].contains(REBIND_KEPT_OLD_HINT)) return null
        val marker = parseAppLog(lines[markerIndex]) ?: return null
        if (marker.level != "W") return null
        val name = REBIND_KEPT_OLD.matchEntire(marker.message)?.groupValues?.get(1) ?: return null
        val dropped = ArrayList<Int>()
        var index = markerIndex - 1
        while (appMessage(lines, index, marker.pid, "E")?.startsWith(STACK_FRAME_PREFIX) == true) {
            dropped.add(index)
            index--
        }
        val exception = appMessage(lines, index, marker.pid, "E")
        if (exception == null || !EFFECT_INIT_FAILURE.matches(exception)) return null
        index--
        val unavailable = appMessage(lines, index, marker.pid, "E")
        if (unavailable != null && unavailable.endsWith(UNAVAILABLE_SUFFIX)) {
            if (!unavailable.startsWith(name)) return null
            dropped.add(index)
            index--
        }
        var steps = 0
        while (index >= 0 && steps < FAILURE_ECHO_LOOKBACK && parseAppLog(lines[index]) == null) {
            if (FRAMEWORK_ECHO.find(lines[index])?.groupValues?.get(1) == marker.pid) dropped.add(index)
            index--
            steps++
        }
        return dropped
    }

    const val BYTES_PER_KB = 1_024L
    private const val SECONDS_PER_MINUTE = 60L
    private const val KEY_GC_COUNT = "art.gc.gc-count"
    private const val KEY_BYTES_ALLOCATED = "art.gc.bytes-allocated"

    /** Batch 329: kunci `Debug.getRuntimeStat` yang dicetak (API 23+; nilai kosong = tak didukung device). */
    val GC_STAT_KEYS: List<String> = listOf(KEY_GC_COUNT, "art.gc.gc-time", KEY_BYTES_ALLOCATED, "art.gc.blocking-gc-count", "art.gc.blocking-gc-time")

    /** Batch 329: bahan bagian "memori & GC proses", semua nilai mentah (KB kecuali dinyatakan lain). [pss] = `Debug.MemoryInfo.getMemoryStats()`, [gc] = [GC_STAT_KEYS]. */
    data class MemoryInfo(
        val processAgeSeconds: Long,
        val javaHeapUsedKb: Long,
        val javaHeapMaxKb: Long,
        val nativeHeapKb: Long,
        val pss: Map<String, String>,
        val gc: Map<String, String>
    )

    /** Laju rata-rata per detik; umur proses 0 atau negatif = 0 (tak bisa dibagi). */
    fun ratePerSecond(total: Long, ageSeconds: Long): Long = if (ageSeconds <= 0L) 0L else total / ageSeconds

    /** [info] `null` = pembacaan gagal. Laju = rata-rata SEJAK PROSES MULAI (bandingkan dua ekspor untuk laju saat ini). */
    fun buildMemorySection(info: MemoryInfo?): String = buildString {
        if (info == null) {
            appendLine("---- memori & GC proses ----")
            appendLine("(gagal dibaca)")
            return@buildString
        }
        appendLine("---- memori & GC proses (umur proses ${info.processAgeSeconds} dtk) ----")
        appendLine("heap Java: terpakai ${info.javaHeapUsedKb} KB dari maks ${info.javaHeapMaxKb} KB; heap native: ${info.nativeHeapKb} KB")
        appendLine("PSS (KB): " + info.pss.entries.joinToString(", ") { "${it.key}=${it.value}" })
        appendLine("GC ART: " + info.gc.entries.joinToString(", ") { "${it.key.removePrefix("art.gc.")}=${it.value.ifEmpty { "?" }}" })
        info.gc[KEY_GC_COUNT]?.toLongOrNull()?.let {
            appendLine("laju GC: ${ratePerSecond(it * SECONDS_PER_MINUTE, info.processAgeSeconds)} per menit (rata-rata sejak proses mulai)")
        }
        info.gc[KEY_BYTES_ALLOCATED]?.toLongOrNull()?.let {
            appendLine("laju alokasi: ${ratePerSecond(it / BYTES_PER_KB, info.processAgeSeconds)} KB/dtk (rata-rata sejak proses mulai)")
        }
    }

    private const val CLOCK_TICK_MS = 10L // USER_HZ = 100 di kernel Android
    private const val STAT_UTIME_INDEX = 11 // field 14 `/proc/<pid>/task/<tid>/stat`, dihitung dari field 3 (sesudah ")")
    private const val STAT_STIME_INDEX = 12
    private const val CPU_TOP_THREADS = 12

    /** Batch 334: satu baris `/proc/self/task/<tid>/stat` -> (nama thread, CPU ms = utime + stime). Nama boleh mengandung spasi/kurung (diambil sampai ")" TERAKHIR). */
    fun parseThreadStat(line: String): Pair<String, Long>? {
        val open = line.indexOf('(')
        val close = line.lastIndexOf(')')
        if (open < 0 || close <= open) return null
        val rest = line.substring(close + 1).trim().split(' ').filter { it.isNotEmpty() }
        val utime = rest.getOrNull(STAT_UTIME_INDEX)?.toLongOrNull() ?: return null
        val stime = rest.getOrNull(STAT_STIME_INDEX)?.toLongOrNull() ?: return null
        return line.substring(open + 1, close) to (utime + stime) * CLOCK_TICK_MS
    }

    /** Batch 334: [processCpuMs] `null` = gagal baca. Persen = CPU proses / umur proses (rata-rata sejak mulai; 100% = satu inti penuh). */
    /** Batch 337: bagian "bypass idle" (murni). [optedIn] = saklar Pengaturan, [neutral] = semua pengaturan tersimpan netral, [serviceBypassed] = status
     *  nyata di service. Baris "kesimpulan" membedakan 4 kasus supaya log langsung menjawab "kenapa efek menyala/mati". */
    fun buildIdleBypassSection(
        optedIn: Boolean, neutral: Boolean, serviceRunning: Boolean, serviceBypassed: Boolean, settings: String, uiVisible: Boolean = false
    ): String = buildString {
        appendLine("---- bypass idle (Hemat baterai saat netral) ----")
        appendLine("saklar Pengaturan: ${if (optedIn) "ON" else "OFF (bawaan)"}")
        appendLine("pengaturan tersimpan: $settings")
        appendLine("semua pengaturan netral: ${if (neutral) "ya" else "tidak"}")
        appendLine("UI terlihat: ${if (uiVisible) "ya (Batch 339: status bypass ditahan selagi UI terbuka)" else "tidak"}")
        appendLine("status di layanan: " + when {
            !serviceRunning -> "layanan mati (tak berlaku)"
            serviceBypassed -> "BYPASS AKTIF (kelima efek mixer sengaja dimatikan)"
            else -> "efek mixer menyala normal"
        })
        appendLine("kesimpulan: " + when {
            !optedIn -> "saklar OFF, efek selalu menyala (perilaku bawaan)"
            !neutral -> "saklar ON tetapi ada pengaturan tak netral, efek menyala"
            !serviceRunning -> "saklar ON dan netral, layanan mati"
            serviceBypassed -> "sesuai harapan (saklar ON + netral = bypass)"
            uiVisible -> "saklar ON + netral, efek sengaja tetap menyala selagi UI terbuka (bypass mulai setelah UI ditutup)"
            else -> "TIDAK SESUAI: saklar ON + netral tetapi efek tidak dalam bypass (cari baris IdleBypass di log)"
        })
    }

    fun buildCpuSection(processCpuMs: Long?, ageSeconds: Long, threads: List<Pair<String, Long>>): String = buildString {
        if (processCpuMs == null) {
            appendLine("---- CPU proses ----")
            appendLine("(gagal dibaca)")
            return@buildString
        }
        val permille = if (ageSeconds <= 0L) 0L else processCpuMs * PERCENT.toLong() * 10 / (ageSeconds * 1_000L)
        appendLine("---- CPU proses (umur proses $ageSeconds dtk) ----")
        appendLine("CPU app: $processCpuMs ms = ${permille / 10}.${permille % 10}% dari satu inti (rata-rata sejak proses mulai). DSP efek audio ada di proses audioserver, TIDAK dihitung di sini.")
        val byName = threads.groupBy({ it.first }, { it.second }).map { (name, values) -> Triple(name, values.size, values.sum()) }
            .sortedByDescending { it.third }.take(CPU_TOP_THREADS)
        appendLine("thread teratas (nama x jumlah: CPU ms): " + byName.joinToString("; ") { "${it.first} x${it.second}: ${it.third}" })
    }

    /** Batch 331/332: satu frame dari `FrameMetrics` (ns). [deadlineNs] <= 0 = tak diketahui (pakai 16,67 ms). [touching] = ada sentuhan/geser/fling
     *  dalam [TOUCH_WINDOW_NS] sebelum frame (pendekatan "sedang scroll"). [intendedVsyncNs] = jam monotonik (untuk laju frame). */
    data class FrameSample(
        val totalNs: Long,
        val drawNs: Long,
        val gpuNs: Long,
        val deadlineNs: Long,
        val intendedVsyncNs: Long = 0L,
        val touching: Boolean = false,
        val layoutNs: Long = 0L,
        val syncNs: Long = 0L,
        val cmdNs: Long = 0L,
        val sheet: Boolean = false
    )

    internal const val TOUCH_WINDOW_NS = 1_500_000_000L
    private const val NS_PER_MS = 1_000_000.0
    private const val NS_PER_SECOND = 1_000_000_000.0
    private const val DEFAULT_DEADLINE_NS = 16_666_667L
    private const val FRAME_60_NS = 16_666_667L
    private const val FRAME_30_NS = 33_333_333L

    /** Persentil nilai terurut (peringkat terdekat); kosong = 0. */
    fun percentile(sorted: List<Long>, percent: Int): Long {
        if (sorted.isEmpty()) return 0L
        val rank = Math.ceil(percent / PERCENT * sorted.size).toInt().coerceIn(1, sorted.size)
        return sorted[rank - 1]
    }

    private fun ms(ns: Long): String = String.format(java.util.Locale.US, "%.1f", ns / NS_PER_MS)

    private fun pct(part: Int, whole: Int): Int = if (whole == 0) 0 else part * PERCENT.toInt() / whole

    internal const val MAX_GAP_NS = 500_000_000L
    private const val LATE_FACTOR = 1.5

    private fun stage(group: List<FrameSample>, pick: (FrameSample) -> Long): String = ms(percentile(group.map(pick).sorted(), 99))

    private fun groupLine(name: String, group: List<FrameSample>): String {
        if (group.isEmpty()) return "$name: 0 frame"
        val total = group.map { it.totalNs }.sorted()
        val gpu = group.map { it.gpuNs }.sorted()
        val draw = group.map { it.drawNs }.sorted()
        val vsyncs = group.map { it.intendedVsyncNs }.filter { it > 0L }
        val spanSeconds = if (vsyncs.size > 1) (vsyncs.max() - vsyncs.min()) / NS_PER_SECOND else 0.0
        val fps = if (spanSeconds > 0.0) String.format(java.util.Locale.US, "%.0f", (vsyncs.size - 1) / spanSeconds) else "?"
        val over60 = group.count { it.totalNs > FRAME_60_NS }
        val over30 = group.count { it.totalNs > FRAME_30_NS }
        // selang antar-frame = kelancaran yang dirasakan (celah > 500 ms = jeda tanpa animasi, bukan patah-patah)
        val gaps = group.zipWithNext { x, y -> y.intendedVsyncNs - x.intendedVsyncNs }.filter { it in 1..MAX_GAP_NS }.sorted()
        val medianGap = percentile(gaps, 50)
        val late = gaps.count { it > medianGap * LATE_FACTOR }
        val gapText = if (gaps.isEmpty()) "selang: ?" else
            "selang ms p50=${ms(medianGap)} p90=${ms(percentile(gaps, 90))} p99=${ms(percentile(gaps, 99))} maks=${ms(gaps.last())}, > 1,5x p50: $late (${pct(late, gaps.size)}%)"
        return "$name: ${group.size} frame (~$fps fps); $gapText; total ms p50=${ms(percentile(total, 50))} p90=${ms(percentile(total, 90))} " +
            "p99=${ms(percentile(total, 99))} maks=${ms(total.last())}; gpu ms p50=${ms(percentile(gpu, 50))} p90=${ms(percentile(gpu, 90))} " +
            "p99=${ms(percentile(gpu, 99))}; gambar(UI thread) ms p50=${ms(percentile(draw, 50))} p90=${ms(percentile(draw, 90))}; " +
            ">16,7ms: $over60 (${pct(over60, group.size)}%), >33,3ms: $over30 (${pct(over30, group.size)}%); " +
            "tahap p99 ms: layout=${stage(group) { it.layoutNs }} gambar=${stage(group) { it.drawNs }} sync/unggah=${stage(group) { it.syncNs }} " +
            "perintah=${stage(group) { it.cmdNs }} gpu=${stage(group) { it.gpuNs }}"
    }

    /** Batch 331/332: ringkasan frame UI, DIPISAH "disentuh/scroll" vs "diam" supaya beban scroll tak tercampur frame spektrum idle.
     *  [label] = tema aktif, [refreshHz] = laju segar layar (0 = tak diketahui). "gambar" = rekam UI thread, "gpu" = waktu GPU: gambar tinggi = beban
     *  rekam, gpu tinggi = beban piksel. Jank berbasis tenggat (total > tenggat) TIDAK dipakai sebagai angka utama: di layar laju-variabel tenggat
     *  bisa jauh lebih besar dari 16,7 ms sehingga selalu 0% (log 06:52 = 0% padahal p50 = 52 ms); dipakai ambang tetap 16,7/33,3 ms. */
    fun buildFrameSection(frames: List<FrameSample>, label: String = "", refreshHz: Float = 0f): String = buildString {
        appendLine("---- frame UI (FrameMetrics, ${frames.size} frame terakhir; tema=${label.ifEmpty { "?" }}; layar ${if (refreshHz > 0f) "%.0f Hz".format(java.util.Locale.US, refreshHz) else "? Hz"}) ----")
        if (frames.isEmpty()) {
            appendLine("(belum ada frame: UI belum aktif sejak proses mulai, atau Android < 12)")
            return@buildString
        }
        appendLine(groupLine("semua", frames))
        appendLine(groupLine("disentuh/scroll (<= 1,5 dtk sejak sentuhan)", frames.filter { it.touching }))
        appendLine(groupLine("diam", frames.filterNot { it.touching }))
        // Batch 428: pisah per jendela supaya geser slider di lembar bawah tak tercampur layar utama.
        appendLine(groupLine("jendela utama", frames.filterNot { it.sheet }))
        appendLine(groupLine("lembar bawah/dialog", frames.filter { it.sheet }))
        val deadlines = frames.map { it.deadlineNs }.filter { it > 0L }.sorted()
        appendLine("tenggat frame p50=${ms(percentile(deadlines, 50))} ms; jank berbasis tenggat: ${frames.count { it.totalNs > (if (it.deadlineNs > 0L) it.deadlineNs else DEFAULT_DEADLINE_NS) }} dari ${frames.size}")
    }

    /** Batch 256: dump sistem yang dilampirkan ke ekspor; [maxLines] membatasi ukuran laporan per dump. */
    data class AudioDump(val service: String, val maxLines: Int)

    val AUDIO_DUMPS: List<AudioDump> = listOf(
        AudioDump("media.audio_flinger", 2_500),
        AudioDump("media.audio_policy", 1_500)
    )

    const val PATH_MAX_READ = 60_000

    /** Derau timestamp dump thread (panjang, tak berguna); sisanya dipertahankan. */
    private val DUMP_NOISE = Regex("ExtendedTimestamp|BOOTTIME offset")

    fun isAudioPathLine(line: String): Boolean = line.isNotBlank() && !DUMP_NOISE.containsMatchIn(line)

    /** Satu bagian laporan. [readLines] = jumlah baris dump yang dibaca (0 + kosong = gagal/tak terbaca). */
    fun buildAudioPathSection(title: String, lines: List<String>, readLines: Int): String = buildString {
        appendLine("---- jalur audio (dumpsys $title, ${lines.size} dari $readLines baris) ----")
        if (lines.isEmpty()) appendLine("(kosong: dump tak terbaca atau tak ada baris)") else lines.forEach { appendLine(it) }
    }

    /** Batch 266: satu efek dari `AudioEffect.queryEffects()` (nilai sudah jadi teks supaya bisa dites di JVM). */
    data class EffectInfo(val typeUuid: String, val uuid: String, val connectMode: String, val name: String, val implementor: String)

    const val ENVIRONMENTAL_REVERB = "Environmental Reverb"
    const val UNKNOWN_EFFECT_TYPE = "tipe tak dikenal"
    private const val MAX_EFFECT_LINES = 300

    /** UUID tipe efek publik AOSP (`AudioEffect.EFFECT_TYPE_*`) -> nama. Tipe lain (vendor, Spatializer, Haptic, dst.) TIDAK ditebak: dicetak
     *  sebagai [UNKNOWN_EFFECT_TYPE] bersama UUID mentahnya, supaya log tetap lengkap tanpa label yang salah. */
    private val KNOWN_EFFECT_TYPES: Map<String, String> = mapOf(
        "0bed4300-ddd6-11db-8f34-0002a5d5c51b" to "Equalizer",
        "0634f220-ddd4-11db-a0fc-0002a5d5c51b" to "Bass Boost",
        "37cc2c00-dddd-11db-8577-0002a5d5c51b" to "Virtualizer",
        "47382d60-ddd8-11db-bf3a-0002a5d5c51b" to "Preset Reverb",
        "c2e5d5f0-94bd-4763-9cac-4e234d06839e" to ENVIRONMENTAL_REVERB,
        "fe3199be-aed0-413f-87bb-11260eb63cf1" to "Loudness Enhancer",
        "7261676f-6d75-7369-6364-28e2fd3ac39e" to "Dynamics Processing",
        "e46b26a0-dddd-11db-8afd-0002a5d5c51b" to "Visualizer",
        "7b491460-8d4d-11e0-bd61-0002a5d5c51b" to "Acoustic Echo Canceler",
        "0a8abfe0-654c-11e0-ba26-0002a5d5c51b" to "Automatic Gain Control",
        "58b4b260-8e06-11e0-aa8e-0002a5d5c51b" to "Noise Suppressor"
    )

    fun effectTypeLabel(typeUuid: String): String = KNOWN_EFFECT_TYPES[typeUuid.trim().lowercase(Locale.US)] ?: UNKNOWN_EFFECT_TYPE

    /** Bagian laporan "efek audio tersedia". [effects] `null` = `queryEffects()` mengembalikan null atau gagal ([error] berisi alasan). */
    fun buildEffectsSection(effects: List<EffectInfo>?, error: String?): String = buildString {
        if (effects == null) {
            appendLine("---- efek audio tersedia (AudioEffect.queryEffects) ----")
            appendLine(if (error != null) "(gagal dibaca: $error)" else "(queryEffects mengembalikan null: device tak melaporkan daftar efek)")
            return@buildString
        }
        val rows = effects.map { it to effectTypeLabel(it.typeUuid) }.sortedWith(compareBy({ it.second }, { it.first.name }))
        appendLine("---- efek audio tersedia (AudioEffect.queryEffects, ${effects.size} efek) ----")
        val counts = rows.groupingBy { it.second }.eachCount()
        appendLine("ringkasan: " + if (counts.isEmpty()) "(kosong)" else counts.entries.joinToString(", ") { "${it.key} x${it.value}" })
        val envCount = counts[ENVIRONMENTAL_REVERB] ?: 0
        appendLine("$ENVIRONMENTAL_REVERB tersedia: " + if (envCount > 0) "ya ($envCount entri)" else "TIDAK (device tak melaporkan tipe ini)")
        rows.take(MAX_EFFECT_LINES).forEach { (e, label) ->
            appendLine("$label | ${e.name} | mode=${e.connectMode} | implementor=${e.implementor} | type=${e.typeUuid} | uuid=${e.uuid}")
        }
        if (rows.size > MAX_EFFECT_LINES) appendLine("(${rows.size - MAX_EFFECT_LINES} efek lain tak ditampilkan)")
    }

    /** Batch 309: bahan bagian "profil kompilasi", semua nilai mentah. Ukuran `-1` = entri tak ada/tak terbaca; [oatFiles] `null` = folder `oat` tak ada/tak terbaca. */
    data class ProfileInfo(
        val processAgeSeconds: Long,
        val verifier: String,
        val apkProfileBytes: Long,
        val apkProfileMetaBytes: Long,
        val oatFiles: Map<String, Long>?
    )

    /** Kode hasil `ProfileVerifier` dicetak MENTAH (tanpa tafsir buatan); tafsir dilakukan saat log dibaca. */
    fun verifierLabel(resultCode: Int, compiledWithProfile: Boolean, enqueuedForCompilation: Boolean): String =
        "kode=$resultCode compiledWithProfile=$compiledWithProfile enqueuedForCompilation=$enqueuedForCompilation"

    private fun sizeLabel(bytes: Long): String = if (bytes < 0) "TIDAK ADA / tak terbaca" else "$bytes byte"

    /** Bagian laporan "profil kompilasi" (Batch 309): umur proses menunjukkan apakah jeda ProfileInstaller (sekitar 5 dtk setelah start) sudah lewat. */
    fun buildProfileSection(info: ProfileInfo): String = buildString {
        appendLine("---- profil kompilasi (ProfileVerifier, isi APK, berkas oat) ----")
        appendLine("umur proses: ${info.processAgeSeconds} dtk")
        appendLine("ProfileVerifier: ${info.verifier}")
        appendLine("APK assets/dexopt/baseline.prof: ${sizeLabel(info.apkProfileBytes)}")
        appendLine("APK assets/dexopt/baseline.profm: ${sizeLabel(info.apkProfileMetaBytes)}")
        val oat = info.oatFiles
        when {
            oat == null -> appendLine("oat: (folder tak ada atau tak terbaca)")
            oat.isEmpty() -> appendLine("oat: (folder kosong)")
            else -> oat.toSortedMap().forEach { (path, bytes) -> appendLine("oat/$path: $bytes byte") }
        }
    }

    /** `aep_debug_yyyyMMdd_HHmmss.txt` — mudah diurutkan dan dikenali di File Manager. */
    fun fileName(timestampMillis: Long): String =
        "aep_debug_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(timestampMillis))}.txt"

    /** Header + baris logcat. Blok galat efek yang sudah ditangani diringkas dulu ([dropHandledEffectFailures], Batch 317), lalu bila baris
     *  melebihi [maxLines] yang DIPERTAHANKAN adalah yang PALING BARU. */
    fun buildReport(header: List<String>, logLines: List<String>, maxLines: Int): String {
        val compact = dropHandledEffectFailures(logLines)
        val kept = if (compact.size > maxLines) compact.takeLast(maxLines) else compact
        return buildString {
            header.forEach { appendLine(it) }
            appendLine("---- logcat Boomly (${kept.size} baris terakhir) ----")
            if (kept.isEmpty()) {
                appendLine("(kosong: belum ada log, atau buffer logcat sudah tertimpa. Ulangi skenario lalu ekspor segera.)")
            } else {
                kept.forEach { appendLine(it) }
            }
        }
    }
}
