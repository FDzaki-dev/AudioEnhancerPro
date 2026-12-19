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
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.annotation.RequiresApi
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku
import kotlin.coroutines.resume

/**
 * Batch 344 (request user: "pop-up install update bisa langsung di skip via shizuku"): hasil pemasangan lewat Shizuku.
 * Semua selain [INSTALLED] berarti pemanggil memakai jalur LAMA (intent installer sistem), jadi update tak pernah buntu.
 */
internal enum class SilentInstallResult {
    /** `pm install` selesai dengan `Success`; sistem akan memulai ulang app (MY_PACKAGE_REPLACED). */
    INSTALLED,

    /** Shizuku tak hidup, atau berkas bukan APK Boomly: tidak mencoba. */
    UNAVAILABLE,

    /** User menolak (atau "Tolak dan jangan tanya lagi") izin Shizuku untuk Boomly. */
    DENIED,

    /** Layanan tak tersambung, `pm install` gagal, atau waktu habis. */
    FAILED
}

/** Aturan murni pemasangan senyap (JVM murni, dites `ShizukuInstallerTest`). */
internal object SilentInstallPolicy {
    /** Tag logcat (ikut Ekspor Log Debug); keluaran mentah `pm` dicatat apa adanya. */
    const val LOG_TAG = "UpdateInstall"

    /** Beda dari `ReverbAccessPolicy.REQUEST_CODE` (2601) supaya hasil dialog izin tak tertukar dengan tombol izin DUMP. */
    const val REQUEST_CODE = 2602

    /** Batas wajar ukuran APK (512 MB); di atasnya dianggap tidak valid, bukan dikirim ke `pm`. */
    const val MAX_APK_BYTES = 512L * 1024L * 1024L
    const val PERMISSION_TIMEOUT_MS = 60_000L
    const val INSTALL_TIMEOUT_MS = 180_000L

    /** Satu-satunya perintah yang dijalankan layanan shell untuk pemasangan; hanya ukuran (angka) yang ditambahkan. */
    private val INSTALL_PREFIX: List<String> = listOf("pm", "install", "-r", "-S")

    /** `null` bila [sizeBytes] di luar 1..[MAX_APK_BYTES] (dipakai layanan shell dan pemanggil, satu sumber). */
    fun installCommand(sizeBytes: Long): List<String>? =
        if (sizeBytes in 1L..MAX_APK_BYTES) INSTALL_PREFIX + sizeBytes.toString() else null

    /** `pm install` sukses hanya bila exit 0 DAN ada baris `Success` (gagal mencetak `Failure` diikuti kode `INSTALL_FAILED_...`). */
    fun installSucceeded(exitCode: Int, output: String): Boolean =
        exitCode == 0 && output.lineSequence().any { it.trim().equals("Success", ignoreCase = true) }

    /** Jalur istimewa hanya untuk APK Boomly sendiri: paket di dalam APK harus sama dengan paket app ini. */
    fun isOwnPackage(archivePackage: String?, ownPackage: String): Boolean = archivePackage != null && archivePackage == ownPackage
}

/**
 * Batch 367 (request user: "silent update otomatis pasca instalasi paket, tanpa konfirmasi"): aturan murni pembaruan otomatis senyap
 * (JVM murni). Unduh begitu rilis baru terdeteksi; pasang HANYA saat UI tak terlihat (app tak tertutup tiba-tiba di depan user) dan
 * HANYA lewat Shizuku yang sudah diberi izin (tanpa dialog izin, tanpa installer sistem). Tiap rilis dicoba SEKALI per proses.
 */
internal object SilentUpdatePolicy {
    /** Tag logcat (ikut Ekspor Log Debug). */
    const val LOG_TAG = "SilentUpdate"

    /** Mulai hanya untuk rilis yang lebih baru dari percobaan terakhir (0 = belum pernah): gagal tak berulang tiap cek 30 dtk. */
    fun shouldStart(runNumber: Int, lastTriedRun: Int): Boolean = runNumber > lastTriedRun

    /** Pasang hanya selagi UI tak terlihat: proses app dimatikan sistem saat `pm install -r`. */
    fun mayInstallNow(uiVisible: Boolean): Boolean = !uiVisible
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

/**
 * Memasang APK update Boomly lewat Shizuku tanpa dialog pemasangan sistem: minta izin Shizuku (bila perlu) -> ikat UserService yang SAMA
 * dengan tombol izin DUMP ([ShizukuGrantService]) -> kirim APK sebagai ParcelFileDescriptor + ukuran (`CODE_INSTALL`) -> baca keluaran
 * `pm install`. Byte APK tak pernah dimuat ke memori aplikasi maupun proses shell (alirkan berkas -> stdin `pm` lewat buffer Okio).
 * Tanpa Shizuku = nol perubahan: pemanggil jatuh ke installer sistem. Sengaja berdiri sendiri (tanpa service audio, tanpa state Compose).
 */
internal object ShizukuInstaller {
    private const val TAG = SilentInstallPolicy.LOG_TAG

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Batch 371 (diagnosis tampil di layar): alasan singkat percobaan pasang Shizuku TERAKHIR tidak berhasil (kosong = berhasil/belum pernah).
     *  Dibaca `BoosterViewModel` untuk Toast saat user mengetuk Pasang, supaya penyebabnya terlihat tanpa ekspor log. */
    @Volatile
    var lastDetail: String = ""
        private set

    private class Reply(val exitCode: Int, val output: String)

    private class Connected(val binder: IBinder, val connection: ServiceConnection)

    /** `promptForPermission = false` (jalur otomatis): izin Shizuku yang belum diberikan = [SilentInstallResult.DENIED] tanpa memunculkan dialog. */
    suspend fun install(context: Context, apk: File, promptForPermission: Boolean = true): SilentInstallResult = withContext(Dispatchers.IO) {
        val app = context.applicationContext
        val size = apk.length()
        if (SilentInstallPolicy.installCommand(size) == null || !isOwnPackageArchive(app, apk)) {
            Log.i(TAG, "Shizuku dilewati: berkas bukan APK Boomly yang valid (ukuran=$size)")
            lastDetail = "berkas bukan APK Boomly yang valid (ukuran $size byte)"
            return@withContext SilentInstallResult.UNAVAILABLE
        }
        if (!shizukuAlive()) {
            Log.i(TAG, "Shizuku dilewati: server Shizuku tidak berjalan, memakai installer sistem")
            lastDetail = "server Shizuku tidak berjalan (buka aplikasi Shizuku lalu mulai lagi)"
            return@withContext SilentInstallResult.UNAVAILABLE
        }
        if (!ensurePermission(promptForPermission)) {
            Log.i(TAG, "Shizuku dilewati: izin Shizuku untuk Boomly tidak diberikan")
            lastDetail = "izin Shizuku untuk Boomly belum diberikan"
            return@withContext SilentInstallResult.DENIED
        }
        val args = userServiceArgs(app)
        val connected = connect(args)
        if (connected == null) {
            Log.w(TAG, "layanan Shizuku tak tersambung dalam ${ReverbAccessPolicy.CONNECT_TIMEOUT_MS} ms")
            lastDetail = "layanan Shizuku tak tersambung dalam ${ReverbAccessPolicy.CONNECT_TIMEOUT_MS} ms"
            return@withContext SilentInstallResult.FAILED
        }
        try {
            val call = scope.async { transactInstall(connected.binder, apk, size) }
            val reply = withTimeoutOrNull(SilentInstallPolicy.INSTALL_TIMEOUT_MS) { call.await() }
            if (reply == null) {
                Log.w(TAG, "pm install tanpa jawaban (gagal/waktu habis ${SilentInstallPolicy.INSTALL_TIMEOUT_MS} ms)")
                lastDetail = "pm install tanpa jawaban (transaksi ditolak/gagal atau waktu habis)"
                SilentInstallResult.FAILED
            } else {
                Log.i(TAG, "pm install: exit=${reply.exitCode} keluaran='${ReverbAccessPolicy.trimOutput(reply.output)}'")
                lastDetail = if (SilentInstallPolicy.installSucceeded(reply.exitCode, reply.output)) "" else "pm exit=${reply.exitCode} ${ReverbAccessPolicy.trimOutput(reply.output)}"
                if (SilentInstallPolicy.installSucceeded(reply.exitCode, reply.output)) SilentInstallResult.INSTALLED else SilentInstallResult.FAILED
            }
        } finally {
            unbind(args, connected.connection)
        }
    }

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

    /** Batch 372: true bila aplikasi Shizuku terpasang (punya activity peluncur; `<queries>` manifest mengizinkan cek ini). */
    fun shizukuAppInstalled(context: Context): Boolean =
        context.packageManager.getLaunchIntentForPackage(ReverbAccessPolicy.SHIZUKU_PACKAGE) != null

    /** Batch 372: panggil [onStarted] tiap kali SERVER Shizuku baru hidup (binder diterima; BUKAN sticky, jadi tak langsung terpanggil bila sudah
     *  hidup). Tanpa polling. Hasilnya = fungsi pelepas pendengar (panggil saat tak perlu menunggu lagi). */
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

    private fun isOwnPackageArchive(app: Context, apk: File): Boolean = try {
        val manager = app.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            manager.getPackageArchiveInfo(apk.absolutePath, PackageManager.PackageInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            manager.getPackageArchiveInfo(apk.absolutePath, 0)
        }
        SilentInstallPolicy.isOwnPackage(info?.packageName, app.packageName)
    } catch (e: Exception) {
        Log.w(TAG, "membaca isi APK gagal", e)
        false
    }

    /** true bila izin Shizuku sudah ada atau baru diberikan lewat dialog; "Tolak dan jangan tanya lagi" = false tanpa memunculkan dialog. */
    private suspend fun ensurePermission(allowPrompt: Boolean): Boolean {
        if (shizukuPermissionGranted()) return true
        if (!allowPrompt || permissionBlocked()) return false
        return withTimeoutOrNull(SilentInstallPolicy.PERMISSION_TIMEOUT_MS) { requestPermission() } ?: false
    }

    private fun shizukuPermissionGranted(): Boolean = try {
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (e: Exception) {
        Log.w(TAG, "checkSelfPermission Shizuku gagal", e)
        false
    }

    private fun permissionBlocked(): Boolean = try {
        Shizuku.shouldShowRequestPermissionRationale()
    } catch (e: Exception) {
        Log.w(TAG, "shouldShowRequestPermissionRationale gagal", e)
        false
    }

    private suspend fun requestPermission(): Boolean = suspendCancellableCoroutine { cont ->
        // Batch 346: object expression (bukan `lateinit var` + lambda): pendengar melepas dirinya lewat `this` yang pasti terisi, tanpa slot
        // `Ref.ObjectRef` yang di bytecode bernilai null saat dibuat (SpotBugs NP_NULL_PARAM_DEREF di tiga pemanggilan `remove...`, CI run 142).
        val listener = object : Shizuku.OnRequestPermissionResultListener {
            override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) {
                if (requestCode == SilentInstallPolicy.REQUEST_CODE) {
                    Shizuku.removeRequestPermissionResultListener(this)
                    if (cont.isActive) cont.resume(grantResult == PackageManager.PERMISSION_GRANTED)
                }
            }
        }
        Shizuku.addRequestPermissionResultListener(listener)
        cont.invokeOnCancellation { Shizuku.removeRequestPermissionResultListener(listener) }
        try {
            Shizuku.requestPermission(SilentInstallPolicy.REQUEST_CODE)
        } catch (e: Exception) {
            Log.w(TAG, "requestPermission gagal", e)
            Shizuku.removeRequestPermissionResultListener(listener)
            if (cont.isActive) cont.resume(false)
        }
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

    /** Kirim APK ke layanan shell sebagai file descriptor (bukan byte) + ukuran; null = transaksi gagal (alasannya dicatat mentah). */
    private fun transactInstall(service: IBinder, apk: File, size: Long): Reply? {
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        return try {
            ParcelFileDescriptor.open(apk, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                data.writeInterfaceToken(ShizukuGrantService.DESCRIPTOR)
                data.writeLong(size)
                pfd.writeToParcel(data, 0)
                if (!service.transact(ShizukuGrantService.CODE_INSTALL, data, reply, 0)) {
                    Log.w(TAG, "transact CODE_INSTALL ditolak layanan Shizuku")
                    null
                } else {
                    reply.readException()
                    Reply(reply.readInt(), reply.readString().orEmpty())
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "transact CODE_INSTALL gagal", e)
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
