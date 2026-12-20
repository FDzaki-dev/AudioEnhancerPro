package com.audioenhancer.booster

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.audiofx.AudioEffect
import android.media.audiofx.BassBoost
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import android.os.Build
import android.os.IBinder
import android.os.Parcel
import android.util.Log
import androidx.work.WorkerParameters
import java.util.Calendar
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import rikka.shizuku.Shizuku

/** Batch 408 (permintaan user: menu instrumentasi mesin di tab Izin untuk menguji kecacatan mekanisme saat R8 shrinking aktif). */
internal enum class EngineProbeId {
    R8_MODE, COMPONENTS, NAMED_CLASSES, CONSTRUCTORS, MATH_LABELS, MATH_CURVES, MATH_GUARDS, SCHEDULE, STORAGE, EFFECTS,

    /** Batch 413: pembuatan efek NYATA singkat (sesi kosong, tak pernah dinyalakan, selalu dilepas). */
    EFFECTS_LIVE,

    /** Batch 413: ikatan UserService Shizuku (proses terpisah) + satu transaksi tanpa efek samping. */
    SHIZUKU,
    SERVICE_STATE, RESOURCES
}

/** PASS = sesuai harapan, FAIL = mekanisme rusak, WARN = tak dapat dipastikan / tak mewakili rilis, INFO = hanya keterangan. */
internal enum class EngineProbeStatus { PASS, FAIL, WARN, INFO }

/** [detail] sengaja netral bahasa (angka, nama kelas, nilai harapan vs hasil) supaya laporan salin-tempel sama di semua bahasa. */
internal data class EngineProbeResult(val id: EngineProbeId, val status: EngineProbeStatus, val detail: String)

internal data class EngineProbeSummary(val pass: Int, val fail: Int, val warn: Int)

/**
 * Instrumentasi mesin untuk build rilis (R8 `isMinifyEnabled` + `isShrinkResources`): menjalankan DI PERANGKAT hal-hal yang hanya bisa rusak setelah
 * pengaburan/pemangkasan dan lolos di tes JVM (yang memakai kelas asli): kelas yang dicari lewat NAMA (komponen manifest, Worker yang namanya disimpan
 * WorkManager, layanan Shizuku), konstruktor yang dicari lewat refleksi (Worker, ViewModel, layanan Shizuku), nilai emas hitungan mesin audio
 * (kurva kompresor/kejernihan, pembatas gain, bypass idle, jadwal, label) yang sama dgn tes unit, baca-tulis penyimpanan, efek audio sistem, dan sumber daya.
 * Tak mengubah service, efek aktif, atau pengaturan pengguna: penyimpanan uji memakai berkas prefs sementara yang dihapus lagi. Batch 413 menambah dua uji
 * yang menyentuh sistem tanpa efek yang terdengar: [effectsLiveResult] membuat lalu melepas efek di sesi audio kosong baru (bukan sesi 0, bukan sesi pemutar,
 * tak pernah dinyalakan) dan [shizukuResult] mengikat UserService di proses TERPISAH (tag sendiri) lalu mengirim satu transaksi dengan token antarmuka yang
 * sengaja salah, yang ditolak layanan SEBELUM perintah apa pun dijalankan.
 */
internal object EngineProbe {

    private const val PKG = "com.audioenhancer.booster"
    private const val TOLERANCE = 0.0001f
    private const val PROBE_PREFS = "engine_probe_tmp"
    private const val SCHEDULE_NOW_MS = 1_800_000_000_000L
    private const val SCHEDULE_MINUTE = 7 * 60 + 5
    private const val MAX_SHOWN_FAILURES = 3
    private const val MAX_TAB = 3

    /** Batch 413: prioritas terendah untuk efek uji (tak pernah merebut kendali dari efek mesin yang sedang hidup). */
    private const val LIVE_PRIORITY = 0

    /** Batch 413: tag + akhiran proses SENDIRI, beda dari `ReverbAccessPolicy.SERVICE_TAG`: melepas layanan uji tak menyentuh proses izin DUMP/pasang senyap. */
    private const val PROBE_TAG = "boomly-engine-probe"
    private const val PROBE_PROCESS_SUFFIX = "probe"
    private const val SHELL_UID = 2000
    private const val ROOT_UID = 0

    /** Batch 413: token antarmuka yang SALAH; wajib beda dari `ShizukuGrantService.DESCRIPTOR` (dijaga tes) supaya `enforceInterface` menolak sebelum perintah jalan. */
    internal const val WRONG_TOKEN = "com.audioenhancer.booster.EngineProbe.wrongToken"

    /** Nama kelas berubah dari nama sumber = R8 mengaburkan (build rilis); sama = R8 mati / build debug. */
    fun isObfuscated(): Boolean =
        EngineProbe::class.java.name != "$PKG.EngineProbe" || EngineProbeResult::class.java.name != "$PKG.EngineProbeResult"

    private class Expect {
        val failures = ArrayList<String>()
        var checks = 0

        fun <T> eq(label: String, expected: T, actual: T) {
            checks++
            if (expected != actual) failures.add("$label expected=${expected ?: "null"} actual=${actual ?: "null"}")
        }

        fun near(label: String, expected: Float, actual: Float) {
            checks++
            if (abs(expected - actual) > TOLERANCE) failures.add("$label expected=$expected actual=$actual")
        }

        fun that(label: String, ok: Boolean) {
            checks++
            if (!ok) failures.add(label)
        }
    }

    private fun check(id: EngineProbeId, block: Expect.() -> Unit): EngineProbeResult {
        val expect = Expect()
        return try {
            expect.block()
            if (expect.failures.isEmpty()) {
                EngineProbeResult(id, EngineProbeStatus.PASS, "${expect.checks}/${expect.checks}")
            } else {
                val shown = expect.failures.take(MAX_SHOWN_FAILURES).joinToString("; ")
                val more = expect.failures.size - MAX_SHOWN_FAILURES
                EngineProbeResult(id, EngineProbeStatus.FAIL, if (more > 0) "$shown (+$more)" else shown)
            }
        } catch (e: Throwable) {
            EngineProbeResult(id, EngineProbeStatus.FAIL, "${e.javaClass.name}: ${e.message.orEmpty()}")
        }
    }

    private fun loads(name: String, loader: ClassLoader): Boolean =
        try {
            Class.forName(name, false, loader)
            true
        } catch (e: ClassNotFoundException) {
            false
        } catch (e: LinkageError) {
            false
        }

    private fun hasConstructor(type: Class<*>, vararg params: Class<*>): Boolean =
        try {
            type.getDeclaredConstructor(*params)
            true
        } catch (e: NoSuchMethodException) {
            false
        }

    /** Uji yang butuh Context (komponen, nama kelas, konstruktor, penyimpanan, efek, sumber daya, mode R8). Urutan hasil = urutan [EngineProbeId]. */
    fun runAndroid(context: Context): List<EngineProbeResult> = listOf(
        modeResult(context),
        componentsResult(context),
        namedClassesResult(context),
        constructorsResult(),
        storageResult(context),
        effectsResult(),
        effectsLiveResult(context),
        shizukuResult(context),
        serviceStateResult(),
        resourcesResult(context)
    )

    /** Uji JVM murni (tanpa Context): hitungan emas mesin audio + jadwal. Dipakai juga oleh tes unit sebagai pembanding build tanpa R8. */
    fun runPure(): List<EngineProbeResult> = listOf(mathLabels(), mathCurves(), mathGuards(), schedule())

    fun runAll(context: Context): List<EngineProbeResult> =
        (runAndroid(context) + runPure()).sortedBy { it.id.ordinal }

    fun summarize(results: List<EngineProbeResult>): EngineProbeSummary = EngineProbeSummary(
        pass = results.count { it.status == EngineProbeStatus.PASS },
        fail = results.count { it.status == EngineProbeStatus.FAIL },
        warn = results.count { it.status == EngineProbeStatus.WARN }
    )

    fun header(context: Context): String {
        val debuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        return "EngineProbe obfuscated=${isObfuscated()} debuggable=$debuggable sdk=${Build.VERSION.SDK_INT}"
    }

    fun formatReport(header: String, results: List<EngineProbeResult>): String =
        (listOf(header) + results.map { "[${it.status}] ${it.id} - ${it.detail}" }).joinToString("\n")

    // ---- Uji berbasis Context ----

    private fun modeResult(context: Context): EngineProbeResult {
        val obfuscated = isObfuscated()
        val debuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        // Tanpa pengaburan, hasil uji TIDAK mewakili rilis: tandai WARN supaya tak disalahartikan sebagai "R8 lolos".
        return EngineProbeResult(
            EngineProbeId.R8_MODE,
            if (obfuscated) EngineProbeStatus.INFO else EngineProbeStatus.WARN,
            "obfuscated=$obfuscated debuggable=$debuggable"
        )
    }

    private fun componentsResult(context: Context): EngineProbeResult = check(EngineProbeId.COMPONENTS) {
        val flags = PackageManager.GET_ACTIVITIES or PackageManager.GET_SERVICES or PackageManager.GET_RECEIVERS or PackageManager.GET_PROVIDERS
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, flags)
        }
        val names = ArrayList<String>()
        info.activities?.forEach { names.add(it.name) }
        info.services?.forEach { names.add(it.name) }
        info.receivers?.forEach { names.add(it.name) }
        info.providers?.forEach { names.add(it.name) }
        that("manifest lists no components", names.isNotEmpty())
        val loader = context.classLoader
        names.forEach { name -> that("missing ${name.substringAfterLast('.')}", loads(name, loader)) }
    }

    /** Kelas yang namanya dipakai LUAR kode (WorkManager menyimpan nama Worker di basis data, Shizuku membuat layanan dari nama): wajib tak berubah nama. */
    private fun namedClassesResult(context: Context): EngineProbeResult = check(EngineProbeId.NAMED_CLASSES) {
        val loader = context.classLoader
        listOf(
            "ShizukuGrantService" to ShizukuGrantService::class.java.name,
            "ScheduleWorker" to ScheduleWorker::class.java.name,
            "ServiceWatchdogWorker" to ServiceWatchdogWorker::class.java.name
        ).forEach { (simple, runtimeName) ->
            val literal = "$PKG.$simple"
            that("$simple renamed to $runtimeName", runtimeName == literal)
            that("$simple not found by name", loads(literal, loader))
        }
    }

    /** Konstruktor yang dicari lewat refleksi: layanan Shizuku (tanpa argumen), Worker (Context, WorkerParameters), ViewModel (Application). */
    private fun constructorsResult(): EngineProbeResult = check(EngineProbeId.CONSTRUCTORS) {
        that("ShizukuGrantService()", hasConstructor(ShizukuGrantService::class.java))
        that("ScheduleWorker(Context, WorkerParameters)", hasConstructor(ScheduleWorker::class.java, Context::class.java, WorkerParameters::class.java))
        that(
            "ServiceWatchdogWorker(Context, WorkerParameters)",
            hasConstructor(ServiceWatchdogWorker::class.java, Context::class.java, WorkerParameters::class.java)
        )
        that("BoosterViewModel(Application)", hasConstructor(BoosterViewModel::class.java, Application::class.java))
    }

    private fun storageResult(context: Context): EngineProbeResult = check(EngineProbeId.STORAGE) {
        val prefs = context.getSharedPreferences(PROBE_PREFS, Context.MODE_PRIVATE)
        prefs.edit().putInt("i", 42).putString("s", "probe").putBoolean("b", true).putFloat("f", 1.5f).apply()
        eq("int", 42, prefs.getInt("i", -1))
        eq("string", "probe", prefs.getString("s", null))
        eq("boolean", true, prefs.getBoolean("b", false))
        near("float", 1.5f, prefs.getFloat("f", 0f))
        prefs.edit().clear().apply()
        eq("cleared", 0, prefs.all.size)
        context.deleteSharedPreferences(PROBE_PREFS)
        that("last tab in range", PrefsHelper.getLastMainTab(context, MAX_TAB) in 0..MAX_TAB)
    }

    /** Efek sistem yang dipakai mesin; tak ada di perangkat = WARN (bukan cacat R8, tapi mesin akan melewati efek itu). */
    private fun effectsResult(): EngineProbeResult = try {
        val types = AudioEffect.queryEffects()?.map { it.type }.orEmpty()
        val wanted = ArrayList<Pair<String, java.util.UUID>>()
        wanted.add("EQUALIZER" to AudioEffect.EFFECT_TYPE_EQUALIZER)
        wanted.add("BASS_BOOST" to AudioEffect.EFFECT_TYPE_BASS_BOOST)
        wanted.add("VIRTUALIZER" to AudioEffect.EFFECT_TYPE_VIRTUALIZER)
        wanted.add("LOUDNESS_ENHANCER" to AudioEffect.EFFECT_TYPE_LOUDNESS_ENHANCER)
        // minSdk aplikasi 24: tipe Dynamics Processing baru ada di API 28, jadi hanya diperiksa di perangkat yang mengenalnya.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) wanted.add("DYNAMICS_PROCESSING" to AudioEffect.EFFECT_TYPE_DYNAMICS_PROCESSING)
        val missing = wanted.filter { it.second !in types }.map { it.first }
        EngineProbeResult(
            EngineProbeId.EFFECTS,
            if (missing.isEmpty()) EngineProbeStatus.PASS else EngineProbeStatus.WARN,
            "${wanted.size - missing.size}/${wanted.size}" + if (missing.isEmpty()) "" else " missing=${missing.joinToString(",")}"
        )
    } catch (e: Throwable) {
        EngineProbeResult(EngineProbeId.EFFECTS, EngineProbeStatus.FAIL, "${e.javaClass.name}: ${e.message.orEmpty()}")
    }

    /** Batch 413: UID server Shizuku yang sah = shell (adb) atau root. */
    internal fun isShellUid(uid: Int): Boolean = uid == SHELL_UID || uid == ROOT_UID

    /**
     * Batch 413: membuat SUNGGUHAN tiap jenis efek yang dipakai mesin di sesi audio kosong (`generateAudioSessionId`, bukan sesi 0 dan bukan sesi pemutar, jadi tak ada audio
     * yang diproses), tak pernah dinyalakan, dan SELALU dilepas di `finally`. Gagal membuat di perangkat = WARN (perangkat/OEM tak mendukung), bukan cacat R8.
     */
    private fun effectsLiveResult(context: Context): EngineProbeResult = try {
        val session = context.getSystemService(AudioManager::class.java)?.generateAudioSessionId() ?: AudioManager.ERROR
        if (session <= 0) {
            EngineProbeResult(EngineProbeId.EFFECTS_LIVE, EngineProbeStatus.WARN, "session=$session")
        } else {
            val creators = ArrayList<Pair<String, () -> AudioEffect>>()
            creators.add("EQUALIZER" to { Equalizer(LIVE_PRIORITY, session) })
            creators.add("BASS_BOOST" to { BassBoost(LIVE_PRIORITY, session) })
            creators.add("VIRTUALIZER" to { Virtualizer(LIVE_PRIORITY, session) })
            creators.add("LOUDNESS_ENHANCER" to { LoudnessEnhancer(session) })
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) creators.add("DYNAMICS_PROCESSING" to { DynamicsProcessing(session) })
            val failed = creators.mapNotNull { (name, create) -> createAndRelease(create)?.let { "$name:$it" } }
            EngineProbeResult(
                EngineProbeId.EFFECTS_LIVE,
                if (failed.isEmpty()) EngineProbeStatus.PASS else EngineProbeStatus.WARN,
                "${creators.size - failed.size}/${creators.size}" + if (failed.isEmpty()) "" else " failed=${failed.joinToString(",")}"
            )
        }
    } catch (e: LinkageError) {
        EngineProbeResult(EngineProbeId.EFFECTS_LIVE, EngineProbeStatus.FAIL, "${e.javaClass.name}: ${e.message.orEmpty()}")
    } catch (e: Exception) {
        EngineProbeResult(EngineProbeId.EFFECTS_LIVE, EngineProbeStatus.WARN, "${e.javaClass.simpleName}: ${e.message.orEmpty()}")
    }

    /** Buat satu efek lalu lepas. null = berhasil; selain itu alasan singkat (nama jenis galat atau "noControl"). */
    private fun createAndRelease(create: () -> AudioEffect): String? {
        var effect: AudioEffect? = null
        return try {
            effect = create()
            if (effect.hasControl()) null else "noControl"
        } catch (e: Exception) {
            e.javaClass.simpleName
        } finally {
            effect?.release()
        }
    }

    private class ProbeConnection : ServiceConnection {
        val latch = CountDownLatch(1)

        @Volatile var binder: IBinder? = null

        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            binder = service
            latch.countDown()
        }

        override fun onServiceDisconnected(name: ComponentName?) = Unit
    }

    /**
     * Batch 413: uji Shizuku, BUKAN pemicu dialog: Shizuku tak hidup / izin Shizuku belum diberikan = WARN (bukan cacat R8). Bila siap, ikat `ShizukuGrantService`
     * di proses terpisah (tag [PROBE_TAG]), pastikan binder hidup, lalu kirim `CODE_GRANT` dengan token antarmuka SALAH: `enforceInterface` melempar SecurityException
     * SEBELUM `pm grant` jalan, jadi terbukti kelas layanan terbentuk lewat nama, `onTransact` menerima transaksi, dan tak ada perintah yang dijalankan.
     * Layanan uji dilepas dengan `remove=true` di `finally`.
     */
    private fun shizukuResult(context: Context): EngineProbeResult = try {
        shizukuProbe(context)
    } catch (e: LinkageError) {
        EngineProbeResult(EngineProbeId.SHIZUKU, EngineProbeStatus.FAIL, "${e.javaClass.name}: ${e.message.orEmpty()}")
    } catch (e: Exception) {
        EngineProbeResult(EngineProbeId.SHIZUKU, EngineProbeStatus.WARN, "${e.javaClass.simpleName}: ${e.message.orEmpty()}")
    }

    private fun shizukuProbe(context: Context): EngineProbeResult {
        if (!Shizuku.pingBinder()) return shizukuWarn("binder=false")
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) return shizukuWarn("binder=true permission=false")
        val uid = Shizuku.getUid()
        val info = "version=${Shizuku.getVersion()} uid=$uid"
        val connection = ProbeConnection()
        val args = Shizuku.UserServiceArgs(ComponentName(context.packageName, ShizukuGrantService::class.java.name))
            .tag(PROBE_TAG)
            .processNameSuffix(PROBE_PROCESS_SUFFIX)
            .daemon(false)
            .version(ReverbAccessPolicy.SERVICE_VERSION)
        Shizuku.bindUserService(args, connection)
        try {
            val binder = if (connection.latch.await(ReverbAccessPolicy.CONNECT_TIMEOUT_MS, TimeUnit.MILLISECONDS)) connection.binder else null
            if (binder == null) return shizukuWarn("$info bind=timeout")
            val problem = when {
                !isShellUid(uid) -> "uid is neither shell nor root"
                !binder.pingBinder() -> "service binder not alive"
                else -> wrongTokenProblem(binder)
            }
            return if (problem == null) {
                EngineProbeResult(EngineProbeId.SHIZUKU, EngineProbeStatus.PASS, "$info bind=ok dispatch=ok")
            } else {
                EngineProbeResult(EngineProbeId.SHIZUKU, EngineProbeStatus.FAIL, "$info $problem")
            }
        } finally {
            try {
                Shizuku.unbindUserService(args, connection, true)
            } catch (e: Exception) {
                Log.w("EngineProbe", "unbindUserService gagal", e)
            }
        }
    }

    private fun shizukuWarn(detail: String): EngineProbeResult = EngineProbeResult(EngineProbeId.SHIZUKU, EngineProbeStatus.WARN, detail)

    /** null = layanan menolak token salah dengan SecurityException (yang diharapkan); selain itu alasan singkat. */
    private fun wrongTokenProblem(binder: IBinder): String? {
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        return try {
            data.writeInterfaceToken(WRONG_TOKEN)
            if (!binder.transact(ShizukuGrantService.CODE_GRANT, data, reply, 0)) {
                "transact rejected"
            } else {
                try {
                    reply.readException()
                    "wrong token was accepted"
                } catch (e: SecurityException) {
                    null
                }
            }
        } finally {
            data.recycle()
            reply.recycle()
        }
    }

    private fun serviceStateResult(): EngineProbeResult =
        EngineProbeResult(EngineProbeId.SERVICE_STATE, EngineProbeStatus.INFO, "running=${AudioEnhancerService.isRunning}")

    private fun resourcesResult(context: Context): EngineProbeResult = check(EngineProbeId.RESOURCES) {
        val res = context.resources
        that("app_name", res.getString(R.string.app_name).isNotBlank())
        that("controls_title", res.getString(R.string.controls_title).isNotBlank())
        that("perm_dash_summary_count", res.getQuantityString(R.plurals.perm_dash_summary_count, 1, 1, 2).isNotBlank())
    }

    // ---- Uji JVM murni: nilai emas = tes unit yang sama (CompressorCurveTest, ClarityCurveTest, OutputGainGuardTest, ...) ----

    private fun mathLabels(): EngineProbeResult = check(EngineProbeId.MATH_LABELS) {
        eq("60 Hz", "60 Hz", formatFreqLabel(60))
        eq("999 Hz", "999 Hz", formatFreqLabel(999))
        eq("1 kHz", "1 kHz", formatFreqLabel(1000))
        eq("16 kHz", "16 kHz", formatFreqLabel(16000))
        near("clamp left", 35f, clampLabelCenter(center = 0f, textWidth = 70f, canvasWidth = 700f))
        near("clamp right", 665f, clampLabelCenter(center = 700f, textWidth = 70f, canvasWidth = 700f))
        near("clamp middle", 350f, clampLabelCenter(center = 350f, textWidth = 70f, canvasWidth = 700f))
        near("clamp wide text", 10f, clampLabelCenter(center = 10f, textWidth = 80f, canvasWidth = 60f))
    }

    private fun mathCurves(): EngineProbeResult = check(EngineProbeId.MATH_CURVES) {
        near("clarity bass band", 0f, ClarityCurve.gainDb(0, 1f))
        near("clarity band 1", 3f, ClarityCurve.gainDb(1, 1f))
        near("clarity band 2", 5f, ClarityCurve.gainDb(2, 1f))
        near("clarity half", 1.5f, ClarityCurve.gainDb(1, 0.5f))
        val vocal = CompressorCurve.band(1, 1f)
        near("vocal attack", 10f, vocal.attackMs)
        near("vocal release", 80f, vocal.releaseMs)
        near("vocal ratio", 20f, vocal.ratio)
        near("vocal threshold", -25f, vocal.thresholdDb)
        near("vocal post gain", 13f, vocal.postGainDb)
        val neutral = CompressorCurve.band(0, 0f)
        near("neutral ratio", 1f, neutral.ratio)
        near("neutral threshold", -1f, neutral.thresholdDb)
        near("neutral post gain", 0f, neutral.postGainDb)
        var previous = 0f
        for (i in 0 until CompressorCurve.BAND_COUNT) {
            val cutoff = OutputGainGuard.band(i).cutoffHz
            near("guard cutoff $i", CompressorCurve.band(i, 0f).cutoffHz, cutoff)
            that("cutoff ascends $i", cutoff > previous)
            previous = cutoff
        }
    }

    private fun mathGuards(): EngineProbeResult = check(EngineProbeId.MATH_GUARDS) {
        eq("guard on", true, OutputGainGuard.isActive(compressorAmount = 0, outputGainDb = 1))
        eq("guard max", true, OutputGainGuard.isActive(compressorAmount = 0, outputGainDb = PrefsHelper.OUTPUT_GAIN_MAX_DB))
        eq("guard gain 0", false, OutputGainGuard.isActive(compressorAmount = 0, outputGainDb = 0))
        eq("guard compressor on", false, OutputGainGuard.isActive(compressorAmount = 1, outputGainDb = 12))
        val flat = List(IdleBypassPolicy.MAX_EQ_BANDS) { 0 }
        eq("idle neutral", true, IdleBypassPolicy.isAllNeutral(0, 0, 0f, 0, 0, flat))
        eq("idle bass", false, IdleBypassPolicy.isAllNeutral(1, 0, 0f, 0, 0, flat))
        eq("idle loudness noise", true, IdleBypassPolicy.isAllNeutral(0, 0, 0.4f, 0, 0, flat))
        eq("idle loudness", false, IdleBypassPolicy.isAllNeutral(0, 0, 1f, 0, 0, flat))
        eq("idle eq", false, IdleBypassPolicy.isAllNeutral(0, 0, 0f, 0, 0, List(IdleBypassPolicy.MAX_EQ_BANDS) { if (it == 3) -200 else 0 }))
    }

    /** Tak bergantung zona waktu: kemunculan berikutnya STRIKT setelah sekarang, <= 25 jam (DST), dan jam-menitnya = target; mask 0 = semua hari. */
    private fun schedule(): EngineProbeResult = check(EngineProbeId.SCHEDULE) {
        val next = ScheduleWorker.nextOccurrence(SCHEDULE_NOW_MS, SCHEDULE_MINUTE)
        that("next after now", next > SCHEDULE_NOW_MS)
        that("within 25h", next - SCHEDULE_NOW_MS <= 25L * 60L * 60_000L)
        val cal = Calendar.getInstance().apply { timeInMillis = next }
        eq("minute of day", SCHEDULE_MINUTE, cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE))
        eq("mask 0 = all days", next, ScheduleWorker.nextOccurrence(SCHEDULE_NOW_MS, SCHEDULE_MINUTE, daysMask = 0))
    }
}
