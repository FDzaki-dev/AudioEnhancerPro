package com.audioenhancer.booster

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Parcel
import android.util.Log
import androidx.annotation.RequiresApi
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku

/** Aturan murni pembaruan otomatis (JVM murni): tiap rilis dicoba sekali per proses, pemasangan hanya selagi UI terlihat (snackbar terbaca). */
internal object SilentUpdatePolicy {
    const val LOG_TAG = "SilentUpdate"

    fun shouldStart(runNumber: Int, lastTriedRun: Int): Boolean = runNumber > lastTriedRun

    fun mayInstallNow(uiVisible: Boolean): Boolean = uiVisible
}

/**
 * Batch 380 (request user: "Buatkan perbaikan permanen!!" setelah `adb shell cmd package compile` terbukti mengurangi lag gulir; log B378/B379 =
 * GPU sudah satu vsync, UI thread 0,6 ms, `compiledWithProfile=false`): aturan murni kompilasi AOT otomatis (JVM murni, dites
 * `ShizukuInstallerTest`). Tiap pemasangan APK baru mengosongkan hasil kompilasi, dan bg-dexopt sistem baru mengompilasi saat idle + mengisi
 * daya (sideload tanpa Play), jadi sampai saat itu kode jalan di interpreter/JIT. Boomly kini meminta Shizuku menjalankan perintah yang SAMA
 * dengan uji user, SEKALI per pemasangan, lalu memulai ulang prosesnya saat idle karena hasil kompilasi baru dipakai proses yang MULAI sesudahnya.
 */
internal object ProfileCompilePolicy {
    /** Tag logcat (ikut Ekspor Log Debug). */
    const val LOG_TAG = "ProfileCompile"

    /** `speed` = AOT seluruh dex (tak bergantung profil): uji B307 `compile -m speed` terasa satset, sedangkan `speed-profile` (uji user B379) masih menyisakan lag. */
    const val FILTER = "speed"

    /** Satu-satunya perintah yang dijalankan layanan shell untuk kompilasi; tanpa argumen dari luar, paket = app ini sendiri. */
    val COMPILE_COMMAND: List<String> = listOf("cmd", "package", "compile", "-m", FILTER, "-f", ReverbAccessPolicy.APP_PACKAGE)

    /** Jeda sejak proses mulai sebelum boleh mengompilasi: lonjakan kerja awal (boot/pembaruan) tak berebut CPU dengan dex2oat. */
    const val SETTLE_MS = 30_000L

    /** `speed` pada HP menengah bisa memakan puluhan detik; waktu habis hanya menghentikan MENUNGGU (dex2oat sistem jalan terus). */
    const val COMPILE_TIMEOUT_MS = 300_000L

    /** Hening (UI tertutup + tak ada pemutaran) selama ini sebelum proses dimulai ulang; jeda antarlagu tak memicu restart. */
    const val RESTART_QUIET_MS = 20_000L

    /** Berkas prefs sendiri (bukan `PrefsHelper`): bukan pengaturan user, tak ikut ekspor/preset. */
    const val PREFS_NAME = "profile_compile"
    const val KEY_DONE_INSTALL_TIME = "done_install_time"

    /** Kompilasi diperlukan bila pemasangan ini (`lastUpdateTime`) belum pernah dikompilasi. 0 = waktu tak terbaca: jangan bertindak. */
    fun needsCompile(installTime: Long, doneInstallTime: Long): Boolean = installTime > 0L && installTime != doneInstallTime

    /** dex2oat berat: hanya selagi UI tertutup (gulir/ketuk user tak bersaing dengannya). */
    fun mayCompileNow(uiVisible: Boolean): Boolean = !uiVisible

    /** Mulai ulang proses hanya saat UI tertutup DAN tak ada audio diputar (efek audio tak terputus terdengar). */
    fun mayRestartNow(uiVisible: Boolean, playbackActive: Boolean): Boolean = !uiVisible && !playbackActive

    /** Sukses = exit 0, tanpa jejak galat, tanpa baris `Failure` (`cmd package compile` mencetak `Success` atau `Failure`). */
    fun compileSucceeded(exitCode: Int, output: String): Boolean =
        ReverbAccessPolicy.commandSucceeded(exitCode, output) && !output.contains("Failure", ignoreCase = true)
}

/** Kompilasi AOT Boomly lewat Shizuku (bukan untuk memasang pembaruan). */
internal object ShizukuInstaller {
    private const val TAG = ProfileCompilePolicy.LOG_TAG

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private class Reply(val exitCode: Int, val output: String)

    private class Connected(val binder: IBinder, val connection: ServiceConnection)

    /**
     * Batch 380: minta layanan shell menjalankan `ProfileCompilePolicy.COMPILE_COMMAND` (kompilasi AOT Boomly sendiri). Jalur otomatis: tanpa
     * dialog izin (izin Shizuku belum ada = false). true hanya bila perintah selesai tanpa galat; keluaran mentah dicatat ke log.
     */
    suspend fun compileSelf(context: Context): Boolean = withContext(Dispatchers.IO) {
        val app = context.applicationContext
        if (!readyWithoutPrompt()) {
            Log.i(ProfileCompilePolicy.LOG_TAG, "kompilasi dilewati: Shizuku belum siap")
            return@withContext false
        }
        val args = userServiceArgs(app)
        val connected = connect(args)
        if (connected == null) {
            Log.w(ProfileCompilePolicy.LOG_TAG, "layanan Shizuku tak tersambung dalam ${ReverbAccessPolicy.CONNECT_TIMEOUT_MS} ms")
            return@withContext false
        }
        try {
            val call = scope.async { transactCompile(connected.binder) }
            val reply = withTimeoutOrNull(ProfileCompilePolicy.COMPILE_TIMEOUT_MS) { call.await() }
            if (reply == null) {
                Log.w(ProfileCompilePolicy.LOG_TAG, "cmd package compile tanpa jawaban (gagal/waktu habis ${ProfileCompilePolicy.COMPILE_TIMEOUT_MS} ms)")
                false
            } else {
                val ok = ProfileCompilePolicy.compileSucceeded(reply.exitCode, reply.output)
                Log.i(ProfileCompilePolicy.LOG_TAG, "compile -m ${ProfileCompilePolicy.FILTER}: exit=${reply.exitCode} sukses=$ok keluaran='${ReverbAccessPolicy.trimOutput(reply.output)}'")
                ok
            }
        } finally {
            unbind(args, connected.connection)
        }
    }

    /** Batch 367: true bila server Shizuku hidup DAN izin untuk Boomly sudah ada (tanpa dialog apa pun). Panggil dari thread IO (IPC binder). */
    fun readyWithoutPrompt(): Boolean = shizukuAlive() && shizukuPermissionGranted()

    /** Panggil [onStarted] tiap kali server Shizuku baru hidup (tanpa polling); hasilnya = fungsi pelepas pendengar. */
    fun listenServerStarted(onStarted: () -> Unit): () -> Unit {
        val listener = Shizuku.OnBinderReceivedListener { onStarted() }
        Shizuku.addBinderReceivedListener(listener)
        return { Shizuku.removeBinderReceivedListener(listener) }
    }

    private fun shizukuAlive(): Boolean = try {
        Shizuku.pingBinder()
    } catch (e: Exception) {
        Log.w(TAG, "pingBinder Shizuku gagal", e)
        false
    }

    private fun shizukuPermissionGranted(): Boolean = try {
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (e: Exception) {
        Log.w(TAG, "checkSelfPermission Shizuku gagal", e)
        false
    }

    /** UserService yang sama dengan tombol izin DUMP (tag/sufiks/versi dari `ReverbAccessPolicy`): satu proses shell, dua kegunaan. */
    private fun userServiceArgs(app: Context): Shizuku.UserServiceArgs =
        Shizuku.UserServiceArgs(ComponentName(app.packageName, ShizukuGrantService::class.java.name))
            .tag(ReverbAccessPolicy.SERVICE_TAG)
            .processNameSuffix(ReverbAccessPolicy.PROCESS_SUFFIX)
            .daemon(false)
            .version(ReverbAccessPolicy.SERVICE_VERSION)

    private suspend fun connect(args: Shizuku.UserServiceArgs): Connected? {
        val ready = CompletableDeferred<IBinder?>()
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                ready.complete(service)
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                ready.complete(null)
            }
        }
        try {
            Shizuku.bindUserService(args, connection)
        } catch (e: Exception) {
            Log.w(TAG, "bindUserService gagal", e)
            return null
        }
        val binder = withTimeoutOrNull(ReverbAccessPolicy.CONNECT_TIMEOUT_MS) { ready.await() }
        if (binder == null) {
            unbind(args, connection)
            return null
        }
        return Connected(binder, connection)
    }

    private fun unbind(args: Shizuku.UserServiceArgs, connection: ServiceConnection) {
        try {
            Shizuku.unbindUserService(args, connection, true)
        } catch (e: Exception) {
            Log.w(TAG, "unbindUserService gagal", e)
        }
    }

    /** Batch 380: transaksi `CODE_COMPILE` (tanpa argumen); null = transaksi gagal (alasannya dicatat). */
    private fun transactCompile(service: IBinder): Reply? {
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        return try {
            data.writeInterfaceToken(ShizukuGrantService.DESCRIPTOR)
            if (!service.transact(ShizukuGrantService.CODE_COMPILE, data, reply, 0)) {
                Log.w(ProfileCompilePolicy.LOG_TAG, "transact CODE_COMPILE ditolak layanan Shizuku")
                null
            } else {
                reply.readException()
                Reply(reply.readInt(), reply.readString().orEmpty())
            }
        } catch (e: Exception) {
            Log.w(ProfileCompilePolicy.LOG_TAG, "transact CODE_COMPILE gagal", e)
            null
        } finally {
            data.recycle()
            reply.recycle()
        }
    }

}

/**
 * Batch 380: penjadwal kompilasi AOT otomatis, hidup di level proses (dipasang `AudioEnhancerApp.onCreate`), BUKAN di ViewModel: tetap jalan
 * walau layar tak pernah dibuka dan tak ikut mati bersama ViewModel. Berbasis kejadian (tanpa polling): siklus Activity, server Shizuku hidup,
 * callback pemutaran audio, dan satu `Handler.postDelayed` untuk jeda hening. Alur per pemasangan APK (`lastUpdateTime`):
 * (1) tunggu [ProfileCompilePolicy.SETTLE_MS] -> (2) UI tertutup + Shizuku siap tanpa dialog -> `ShizukuInstaller.compileSelf` -> (3) catat
 * pemasangan ini selesai -> (4) saat UI tertutup & tak ada pemutaran selama [ProfileCompilePolicy.RESTART_QUIET_MS], mulai ulang proses
 * (`Process.killProcess`; service foreground START_STICKY dihidupkan lagi sistem) supaya proses baru memakai hasil kompilasi. Gagal = diam + log,
 * dicoba lagi hanya pada proses berikutnya (SEKALI per proses). Tanpa Shizuku = nol perubahan.
 */
internal object ProfileCompileScheduler {
    private const val TAG = ProfileCompilePolicy.LOG_TAG

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val main = Handler(Looper.getMainLooper())
    private val startedActivities = AtomicInteger(0)

    // Lint StaticFieldLeak (preseden `ShizukuGrant`): yang disimpan HANYA `Application` (umur = umur proses), bukan Activity.
    @SuppressLint("StaticFieldLeak")
    @Volatile private var app: Application? = null

    /** Pemasangan ini butuh kompilasi (hasil baca prefs + `lastUpdateTime`). */
    @Volatile private var pending = false

    /** Jeda [ProfileCompilePolicy.SETTLE_MS] sejak proses mulai sudah lewat. */
    @Volatile private var settled = false

    @Volatile private var compiling = false

    /** Sudah mencoba (berhasil atau gagal) pada proses ini: tak mengulang sampai proses berikutnya. */
    @Volatile private var triedThisProcess = false

    @Volatile private var installTime = 0L

    /** Kompilasi sukses, proses menunggu momen hening untuk dimulai ulang. Atomic (bukan `var` statis) supaya SpotBugs ST_WRITE_TO_STATIC bersih. */
    private val restartPending = AtomicBoolean(false)

    private val restartRunnable = Runnable { restartIfQuiet() }

    /** Panggil SEKALI dari `Application.onCreate` (thread utama): pasang pemantau Activity, lalu siapkan keputusan di thread IO. */
    fun start(application: Application) {
        if (app != null) return
        app = application
        application.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) {
                startedActivities.incrementAndGet()
                evaluate()
            }

            override fun onActivityStopped(activity: Activity) {
                if (startedActivities.get() > 0) startedActivities.decrementAndGet()
                evaluate()
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
            override fun onActivityResumed(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        })
        scope.launch { prepare(application) }
    }

    private suspend fun prepare(application: Application) {
        try {
            val time = installTimeOf(application)
            val done = application.getSharedPreferences(ProfileCompilePolicy.PREFS_NAME, Context.MODE_PRIVATE)
                .getLong(ProfileCompilePolicy.KEY_DONE_INSTALL_TIME, 0L)
            if (!ProfileCompilePolicy.needsCompile(time, done)) {
                Log.i(TAG, "pemasangan ini sudah dikompilasi (atau waktu pasang tak terbaca): tidak ada tindakan")
                return
            }
            installTime = time
            pending = true
            // Server Shizuku baru hidup (mis. setelah HP restart) -> coba lagi; pendengar hidup sepanjang proses selama kompilasi belum selesai.
            ShizukuInstaller.listenServerStarted { main.post { evaluate() } }
            delay(ProfileCompilePolicy.SETTLE_MS)
            settled = true
            main.post { evaluate() }
        } catch (e: Exception) {
            Log.w(TAG, "menyiapkan kompilasi otomatis gagal", e)
        }
    }

    /** Keputusan murni dari status terkini; murah, aman dipanggil berulang dari kejadian (thread utama). */
    private fun evaluate() {
        if (restartPending.get()) {
            scheduleRestartIfQuiet()
            return
        }
        if (!pending || !settled || compiling || triedThisProcess) return
        if (!ProfileCompilePolicy.mayCompileNow(startedActivities.get() > 0)) return
        compiling = true
        scope.launch { runCompile() }
    }

    private suspend fun runCompile() {
        val application = app
        try {
            if (application == null || !ShizukuInstaller.readyWithoutPrompt()) {
                Log.i(TAG, "Shizuku belum siap tanpa dialog: menunggu server/izin")
                return
            }
            triedThisProcess = true
            Log.i(TAG, "memulai kompilasi AOT (compile -m ${ProfileCompilePolicy.FILTER}) untuk pemasangan $installTime")
            if (ShizukuInstaller.compileSelf(application)) {
                application.getSharedPreferences(ProfileCompilePolicy.PREFS_NAME, Context.MODE_PRIVATE).edit()
                    .putLong(ProfileCompilePolicy.KEY_DONE_INSTALL_TIME, installTime).apply()
                pending = false
                main.post { beginRestartWait() }
            }
        } catch (e: Exception) {
            Log.w(TAG, "kompilasi otomatis gagal", e)
        } finally {
            compiling = false
        }
    }

    private fun beginRestartWait() {
        restartPending.set(true)
        // API 24-25 tak punya AudioPlaybackCallback: tanpa pemantau, playbackActive() = true (ragu = jangan mulai ulang).
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val audio = app?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                if (audio != null) registerPlaybackCallback(audio)
            } catch (e: Exception) {
                Log.w(TAG, "mendaftar callback pemutaran gagal", e)
            }
        }
        scheduleRestartIfQuiet()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun registerPlaybackCallback(audio: AudioManager) {
        audio.registerAudioPlaybackCallback(RestartPlaybackCallback { scheduleRestartIfQuiet() }, main)
    }

    private fun scheduleRestartIfQuiet() {
        main.removeCallbacks(restartRunnable)
        if (ProfileCompilePolicy.mayRestartNow(startedActivities.get() > 0, playbackActive())) {
            main.postDelayed(restartRunnable, ProfileCompilePolicy.RESTART_QUIET_MS)
        }
    }

    private fun restartIfQuiet() {
        if (!ProfileCompilePolicy.mayRestartNow(startedActivities.get() > 0, playbackActive())) return
        Log.i(TAG, "kompilasi selesai & hening: memulai ulang proses agar memakai kode hasil kompilasi (service START_STICKY dihidupkan sistem)")
        android.os.Process.killProcess(android.os.Process.myPid())
    }

    /** Ada audio aktif di perangkat? Gagal membaca = dianggap aktif (jangan memulai ulang bila ragu). */
    private fun playbackActive(): Boolean = try {
        val audio = app?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        audio == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O || audio.activePlaybackConfigurations.isNotEmpty()
    } catch (e: Exception) {
        Log.w(TAG, "membaca pemutaran aktif gagal", e)
        true
    }

    private fun installTimeOf(application: Application): Long {
        val manager = application.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            manager.getPackageInfo(application.packageName, PackageManager.PackageInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            manager.getPackageInfo(application.packageName, 0)
        }
        return info.lastUpdateTime
    }
}

/** Pemantau pemutaran audio untuk [ProfileCompileScheduler]; kelas terpisah ber-`@RequiresApi` agar tak dimuat di API 24-25. */
@RequiresApi(Build.VERSION_CODES.O)
private class RestartPlaybackCallback(private val onChanged: () -> Unit) : AudioManager.AudioPlaybackCallback() {
    override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>?) {
        onChanged()
    }
}
