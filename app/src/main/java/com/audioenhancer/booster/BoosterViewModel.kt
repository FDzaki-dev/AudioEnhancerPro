package com.audioenhancer.booster

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference

private const val SLIDER_APPLY_MIN_INTERVAL_MS = 40L

// Batch 17 (audit High #2, lanjutan Batch 16): ekstraksi state + business logic seputar
// koneksi ke AudioEnhancerService dari MainActivity.kt ke sini. Plain AndroidViewModel,
// TANPA DI framework — Hilt sempat dipasang di Batch 18, TAPI DICABUT lagi di Batch 49
// (lihat CHANGELOG.md v1.86.0): satu-satunya titik inject yang pernah dipakai Hilt di
// project ini adalah `Application` ke constructor class ini, dan itu sudah didapat
// GRATIS oleh `by viewModels()` (activity-ktx) lewat `SavedStateViewModelFactory` bawaan
// AndroidX — factory itu SUDAH TAHU cara construct subclass `AndroidViewModel` manapun
// lewat constructor `(Application)` tanpa DI framework apapun (mekanisme resmi AndroidX
// sejak awal library ViewModel, BUKAN fitur baru/reka-reka). Hilt+kapt di project sekecil
// ini gak pernah benar-benar dibutuhkan — cuma nambah waktu compile (kapt annotation
// processing) buat 1 baris `Application` yang toh sudah otomatis.
//
// Kenapa AndroidViewModel (bukan ViewModel polos): bindService/unbindService di sini
// SENGAJA pakai `getApplication()` (application Context), bukan Activity Context — ini
// PERUBAHAN PERILAKU kecil dari sebelumnya (dulu bind pakai Activity Context di
// MainActivity langsung). Alasannya: ViewModel outlive Activity Context per-definisi
// (VM bisa hidup lebih lama dari 1 instance Activity kalau ada config change), jadi
// nyimpen Activity Context di dalam ViewModel adalah context-leak risk. Application
// Context aman dipakai buat bindService karena app ini TIDAK butuh Activity Context
// spesifik untuk itu (cuma butuh Context apa pun yang valid). Siklus bind/unbind
// (attemptBindService di init lifecycle activity, unbind di onCleared) secara PRAKTIS
// nyaris sama seperti sebelumnya karena rotasi/config change sudah dideprioritaskan
// user (lihat PROJECT_STATE.md), jadi ViewModel ini efektifnya tetap 1:1 umur dengan
// MainActivity di app ini. BELUM divalidasi runtime — kalau ada gejala aneh soal
// binding/unbinding setelah update, laporkan, ini kandidat pertama yang dicurigai.
class BoosterViewModel(application: Application) : AndroidViewModel(application) {

    /** Status koneksi ke AudioEnhancerService — dipakai UI untuk loading/error state eksplisit. */
    enum class ConnectionState { CONNECTING, CONNECTED, ERROR }

    // Batch 152 (lint StaticFieldLeak): Service = Context, tapi referensi ini DILEPAS di
    // `onServiceDisconnected()` & `onCleared()` (dan semua akses digerbang `bound`), jadi tidak bocor.
    @android.annotation.SuppressLint("StaticFieldLeak")
    // Batch 189: @Volatile — dibaca juga oleh worker apply EQ di Dispatchers.IO (ditulis di Main).
    @Volatile private var service: AudioEnhancerService? = null
    private var bound = false

    // Batch 335: `bound` hanya benar SESUDAH `onServiceConnected` dan kembali salah di `onServiceDisconnected`, padahal koneksi tetap terdaftar di
    // sistem sampai `unbindService` (dokumentasi Context.bindService: panggil `unbindService` apa pun hasil `bindService`). `onCleared` yang
    // hanya memeriksa `bound` melewatkan unbind bila ViewModel dibuang sebelum koneksi tersambung / sesudah putus -> `ServiceConnection` (dan
    // ViewModel + state Compose-nya) tertinggal di sistem. Bendera terpisah ini = "sudah pernah meminta bind, belum di-unbind".
    private var bindRequested = false

    // Status koneksi ke service, dipakai untuk tampilkan loading/error state eksplisit di UI —
    // sebelumnya kalau bindService() gagal total, app cuma diam tanpa penjelasan sama sekali.
    var connectionState by mutableStateOf(ConnectionState.CONNECTING)
        private set

    var bassSupported by mutableStateOf(true); private set
    var virtualizerSupported by mutableStateOf(true); private set
    var loudnessSupported by mutableStateOf(true); private set
    // Batch 121 (Fase 8 ROI #4 "Compressor"): pola SAMA PERSIS 3 field *Supported di
    // atas — dibaca sekali saat konek (onServiceConnected), lihat `compressorEffectState`
    // di bawah untuk state yang BISA berubah selagi service jalan.
    var compressorSupported by mutableStateOf(true); private set
    var bassStrengthSupported by mutableStateOf(true); private set
    var virtualizerStrengthSupported by mutableStateOf(true); private set

    // Batch 58: surfacing AudioEnhancerService.EffectState (Batch 57) — sebelumnya cuma
    // "supported/tidak" yang dibaca SEKALI saat konek (di atas), sekarang effect state
    // BISA berubah kapan saja SELAGI service jalan (mis. CONTROL_LOST kalau OS mencabut
    // kontrol ke app lain) — makanya perlu di-poll berkala, bukan cuma sekali. Pola
    // polling 1 detik ini SENGAJA MIRIP `isRunning` di ServiceStatusBadge/PowerToggleRow
    // (BoosterScreen.kt) — tapi ditaruh DI SINI (ViewModel, pakai `viewModelScope`) bukan
    // di Composable, karena `bassState` dkk adalah field INSTANCE Service (bukan
    // companion/static seperti `isRunning`), butuh referensi `service` yang cuma dipegang
    // ViewModel ini secara private. PERTAMA KALI `viewModelScope`/`delay` loop dipakai di
    // file ini — belum divalidasi runtime, kandidat pertama dicurigai kalau UI badge baru
    // (BoosterScreen, batch ini) tidak pernah update.
    var bassEffectState by mutableStateOf(AudioEnhancerService.EffectState.UNAVAILABLE); private set
    var virtualizerEffectState by mutableStateOf(AudioEnhancerService.EffectState.UNAVAILABLE); private set
    var loudnessEffectState by mutableStateOf(AudioEnhancerService.EffectState.UNAVAILABLE); private set
    var equalizerEffectState by mutableStateOf(AudioEnhancerService.EffectState.UNAVAILABLE); private set
    // Batch 121: band MBC kompresor berbagi `dynamicsState` di sisi Service (lihat
    // `AudioEnhancerService.compressorState`) — dipoll di loop 1 detik yang SAMA seperti
    // 4 EffectState di atas, BUKAN loop terpisah.
    var compressorEffectState by mutableStateOf(AudioEnhancerService.EffectState.UNAVAILABLE); private set
    // Batch 276: jangkauan slider Compressor/Vocal Focus di profil DynamicsProcessing aktif (tangga profil B264) — dipoll di loop 1 detik
    // YANG SAMA. Default FULL = tanpa penanda, jadi device normal TIDAK berubah.
    var compressorReach by mutableStateOf(CompressorReach.FULL); private set
    // Batch 120 (Fase 8E, spectrum visualizer, part 1/2 - lihat PROJECT_STATE.md RESUME
    // POINT): DIPOLL TERPISAH di init block (interval jauh lebih pendek dari loop
    // EffectState 1 detik di atas — lihat komentar loop-nya). `visualizerEffectState`
    // UNAVAILABLE bisa berarti izin RECORD_AUDIO belum ada ATAU device tidak didukung;
    // Part 2 (UI, belum dikerjakan) cek `service.hasRecordAudioPermission()` terpisah
    // buat bedakan 2 kasus itu.
    var visualizerEffectState by mutableStateOf(AudioEnhancerService.EffectState.UNAVAILABLE); private set
    var spectrumLevels by mutableStateOf(FloatArray(AudioEnhancerService.SPECTRUM_BAND_COUNT)); private set

    // Fase 0 item #9 (PROJECT_STATE.md TODO/ROADMAP): "Output-changed" adalah 1 dari
    // 5 state yang diminta dibedakan eksplisit di UI — 4 lainnya (Unsupported/
    // Strength-unsupported/Control-lost/Failed) sudah disurface sejak Batch 57-59.
    // `AudioEnhancerService.lastOutputRouteDescription` sudah ada sejak Batch 83 tapi
    // write-only (tidak pernah dibaca UI manapun) — dipoll di loop yang SAMA seperti
    // EffectState di bawah, BUKAN loop baru. `null` = belum ada perpindahan route
    // sejak service ini hidup (kondisi normal, banner tidak tampil).
    var lastOutputRouteInfo by mutableStateOf<String?>(null); private set
    // Dismiss manual oleh user (pola SAMA seperti "Nyalakan Lagi" ControlRecoveryBanner) —
    // dibedakan dari `lastOutputRouteInfo` supaya banner tidak nongol lagi selama route
    // SAMA belum berubah lagi, meski deskripsi tetap tersimpan (bukan dihapus).
    var outputRouteInfoDismissed by mutableStateOf(false); private set

    fun dismissOutputRouteInfo() {
        outputRouteInfoDismissed = true
    }

    // Info equalizer per-band, diisi begitu service konek (band count 0 = belum siap/tidak didukung).
    var equalizerSupported by mutableStateOf(false); private set
    var equalizerBandCount by mutableIntStateOf(0); private set
    var equalizerLevelMin by mutableStateOf<Short>(-1500); private set
    var equalizerLevelMax by mutableStateOf<Short>(1500); private set
    var equalizerCenterFreqsHz by mutableStateOf<List<Int>>(emptyList()); private set
    var equalizerInitialLevels by mutableStateOf<List<Short>>(emptyList()); private set

    // Menyimpan perubahan slider yang terjadi SEBELUM bindService() selesai konek (race condition:
    // user geser slider dalam <100ms setelah app dibuka). Diterapkan begitu service tersedia,
    // supaya perubahan itu tidak diam-diam hilang.
    private var pendingBass: Short? = null
    private var pendingVirtualizer: Short? = null
    private var pendingLoudness: Float? = null
    private var pendingCompressor: Int? = null // Batch 121
    private var pendingVocalFocus: Int? = null // Batch 209
    private var pendingClarity: Int? = null // Batch 282
    private var pendingOutputGain: Int? = null // Batch 340
    private val pendingEqualizerBands = mutableMapOf<Int, Short>()

    // Batch 189 (request user "gejala masih kambuh, perluas optimalisasi" — tab Equalizer Manual):
    // `AudioEnhancerService.setEqualizerBand` = `Equalizer.setBandLevel` (binder ke audioserver,
    // BISA memblok puluhan ms) + tulis prefs. SEBELUMNYA dipanggil LANGSUNG di Main tiap notch drag →
    // UI tersendat. Sekarang: nilai terbaru per band ditaruh di `eqLatestMb` (last-write-wins) lalu
    // worker tunggal di `Dispatchers.IO` mengosongkannya — drag cepat melewati banyak notch cuma
    // meng-apply nilai TERAKHIR tiap band. Urutan per band terjaga; `Service` tak berubah.
    private val eqLatestMb = ConcurrentHashMap<Int, Short>()
    private val eqApplyKick = Channel<Unit>(Channel.CONFLATED)

    // Batch 279 (request user "tetap urus slider nya!!"): pola B189 diperluas ke slider Bass/Virtualizer/Loudness/Compressor/Vocal Focus.
    // SEBELUMNYA tiap notch drag memanggil service LANGSUNG di Main: Compressor/Vocal Focus = ±6 panggilan binder (3 band MBC + band presence)
    // + tulis prefs per notch, Bass/Virtualizer/Loudness = 1 panggilan binder + prefs per notch. Sekarang nilai terbaru tiap slider ditaruh
    // di slot (last-write-wins) dan worker tunggal yang SAMA dengan EQ (Dispatchers.IO) menerapkannya, jadi drag cepat hanya meng-apply nilai
    // TERAKHIR dan Main tak lagi menunggu audioserver. Service tak berubah. Prefs tetap ditulis oleh setter service pada nilai yang di-apply
    // (TIDAK ditunda sampai drag selesai: guard efek membandingkan efek dengan prefs, jadi prefs tertinggal bisa memicu pemulihan ke nilai lama).
    private val latestBass = AtomicReference<Short?>(null)
    private val latestVirtualizer = AtomicReference<Short?>(null)
    private val latestLoudness = AtomicReference<Float?>(null)
    private val latestCompressor = AtomicReference<Int?>(null)
    private val latestVocalFocus = AtomicReference<Int?>(null)
    private val latestClarity = AtomicReference<Int?>(null) // Batch 282
    private val latestOutputGain = AtomicReference<Int?>(null) // Batch 340

    init {
        viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                if (eqApplyKick.receiveCatching().isClosed) break
                applyLatestEqualizerBands()
                applyLatestSliders()
                // Batch 450: jeda antar-putaran agar geser slider tak membanjiri audioserver; kick CONFLATED menjamin nilai terakhir tetap diterapkan.
                delay(SLIDER_APPLY_MIN_INTERVAL_MS)
            }
        }
    }

    private fun hasLatestSliderValues(): Boolean =
        latestBass.get() != null || latestVirtualizer.get() != null || latestLoudness.get() != null ||
            latestCompressor.get() != null || latestVocalFocus.get() != null || latestClarity.get() != null ||
            latestOutputGain.get() != null

    /** Batch 279: terapkan nilai TERBARU tiap slider (urutan tetap). Service putus: slot dibiarkan terisi (tidak diambil) dan diterapkan
     *  saat konek lagi (kick di `onServiceConnected`). Satu slider gagal tidak menghentikan yang lain. */
    private fun applyLatestSliders() {
        val svc = service ?: return
        applyLatest(latestBass, "Bass") { svc.setBassStrength(it) }
        applyLatest(latestVirtualizer, "Virtualizer") { svc.setVirtualizerStrength(it) }
        applyLatest(latestLoudness, "Loudness") { svc.setLoudnessGain(it) }
        applyLatest(latestCompressor, "Compressor") { svc.setCompressorAmount(it) }
        applyLatest(latestVocalFocus, "Vocal Focus") { svc.setVocalFocus(it) }
        applyLatest(latestClarity, "Clarity") { svc.setClarity(it) }
        applyLatest(latestOutputGain, "Output Gain") { svc.setOutputGain(it) } // Batch 340
    }

    private fun <T : Any> applyLatest(slot: AtomicReference<T?>, name: String, action: (T) -> Unit) {
        val value = slot.getAndSet(null) ?: return
        try {
            action(value)
        } catch (e: Exception) {
            android.util.Log.e("BoosterViewModel", "Gagal apply slider $name", e)
        }
    }

    private fun applyLatestEqualizerBands() {
        for (band in eqLatestMb.keys.sorted()) {
            // Service putus: nilai TETAP di map, diterapkan saat konek lagi (kick di onServiceConnected).
            val svc = service ?: return
            val level = eqLatestMb.remove(band) ?: continue
            try {
                svc.setEqualizerBand(band.toShort(), level)
            } catch (e: Exception) {
                android.util.Log.e("BoosterViewModel", "Gagal apply EQ band $band", e)
            }
        }
    }

    // Fitur baru: in-app update (UpdateManager.kt, diminta user eksplisit). `updateInfo`
    // null = belum ada update (atau belum dicek/gagal cek — checkForUpdate() menelan
    // exception jadi null, lihat komentar di sana). `downloadProgress` null = TIDAK
    // sedang mengunduh (beda dari 0f = baru mulai), dipakai UI buat tahu kapan tampilkan
    // progress bar. `downloadedApkFile` terisi begitu unduhan selesai — dipertahankan
    // (bukan langsung dibuang) supaya tombol "Pasang Sekarang" bisa retry tanpa unduh
    // ulang kalau user sempat dismiss layar installer sistem.
    var updateInfo by mutableStateOf<UpdateManager.UpdateInfo?>(null); private set
    var updateDownloadProgress by mutableStateOf<Float?>(null); private set
    var downloadedApkFile by mutableStateOf<File?>(null); private set
    var updateDownloadFailed by mutableStateOf(false); private set

    /** Batch 413 (keluhan user: tombol pasang senyap "diam membatu, tahu-tahu sudah ter-update"): true SELAMA APK sedang dipasang (Shizuku `pm install`
     *  atau menunggu layanan shell). Fase ini dulu tak punya state sama sekali: "Pasang Sekarang" tak mengubah apa pun di layar, dan "Unduh & Pasang" dengan
     *  APK dari cache tertahan di "Mengunduh 0%". UI membaca ini untuk menampilkan "Memasang update…". */
    var updateInstalling by mutableStateOf(false); private set

    /** Batch 420 (Aurora Borealis Fase 5, siklus warna TANPA timer): fase warna aktif 0..3 (tema lain mengabaikannya). Start dingin = Fase 0 (Boreal Emerald, tampilan lama);
     *  maju SATU langkah tiap UI terlihat lagi setelah benar-benar berhenti (bukan rotasi layar); terkunci Fase 0 saat animasi sistem mati / hemat baterai. Hidup di ViewModel
     *  supaya selamat dari rotasi. Tanpa timer/polling/animasi. */
    var auroraPhase by mutableIntStateOf(0); private set
    private var auroraPhaseDue = false

    /** Batch 421: fase warna yang DIPILIH user (bitmask `BorealPhaseMask`, disimpan di prefs). Semua = berganti tiap UI terlihat lagi; 1 = terkunci; beberapa = berganti di antaranya. */
    var auroraPhaseMask by mutableIntStateOf(PrefsHelper.getAuroraPhaseMask(application)); private set

    init {
        auroraPhase = BorealPhaseMask.first(auroraPhaseMask) // start dingin = fase terpilih pertama (default: Fase 0)
    }

    /** Ketuk fase di layar Fase warna: nyalakan/matikan (minimal satu fase tetap menyala). Fase yang baru dinyalakan langsung dipratinjau. */
    fun toggleAuroraPhase(phase: Int) {
        val mask = BorealPhaseMask.toggle(auroraPhaseMask, phase)
        auroraPhaseMask = mask
        PrefsHelper.setAuroraPhaseMask(getApplication(), mask)
        auroraPhaseDue = false
        auroraPhase = if (BorealPhaseMask.contains(mask, phase)) phase else if (BorealPhaseMask.contains(mask, auroraPhase)) auroraPhase else BorealPhaseMask.first(mask)
    }

    fun onUiStopped(changingConfigurations: Boolean) {
        if (!changingConfigurations) auroraPhaseDue = true
    }

    fun onUiStarted(phaseLocked: Boolean) {
        if (phaseLocked) {
            auroraPhase = BorealPhaseMask.first(auroraPhaseMask)
            auroraPhaseDue = false
        } else if (auroraPhaseDue) {
            auroraPhase = BorealPhaseMask.next(auroraPhase, auroraPhaseMask)
            auroraPhaseDue = false
        }
    }

    // Batch 73: state tombol "Cek Update Sekarang" (SettingsScreen baru) — TERPISAH
    // dari `updateInfo` (silent auto-check) karena butuh bedakan ke user: belum pernah
    // dicek manual (IDLE), lagi mengecek (CHECKING), sudah dicek & TERNYATA paling
    // baru (UP_TO_DATE), ketemu update (FOUND — `updateInfo` di atas ikut di-set,
    // biar UpdateBanner otomatis muncul balik ke layar utama), atau gagal (ERROR).
    enum class ManualUpdateCheckState { IDLE, CHECKING, UP_TO_DATE, FOUND, ERROR }
    var manualUpdateCheckState by mutableStateOf(ManualUpdateCheckState.IDLE); private set

    // Batch 299: bookkeeping cek update OTOMATIS (kebijakan: `UpdateCheckPolicy`). WAJIB dideklarasi SEBELUM
    // `init` yang memanggil `autoCheckForUpdate()` (viewModelScope = Main.immediate jalan langsung di init).
    private var updateCheckJob: Job? = null
    private var lastUpdateCheckAtMs: Long? = null
    private var lastUpdateCheckFailed = false
    private var updateBackoffUntilMs = 0L // Batch 301: cek otomatis ditahan sampai jam monoton ini (rate-limit GitHub)

    // Batch 367: bookkeeping pembaruan otomatis senyap (kebijakan: `SilentUpdatePolicy`). WAJIB dideklarasi SEBELUM `init`
    // (cek update pertama bisa selesai dan memanggil `startSilentUpdate` dari coroutine Main.immediate).
    private var silentUpdateJob: Job? = null
    private var silentInstalling = false
    // Batch 369: berkas APK yang pemasangan Shizuku-nya sudah gagal sekali lewat tombol manual (tap kedua = jalan keluar installer sistem).
    private var shizukuFailedApk: String? = null

    // Batch 372: APK terunduh yang pemasangannya DITAHAN karena Shizuku belum aktif (mis. sesudah HP restart). Dilanjutkan otomatis dari
    // berkas yang sama (tanpa unduh ulang) begitu server Shizuku hidup atau user kembali ke app. `heldTaps` > 0 = user sudah mengetuk Pasang.
    private var heldApk: File? = null
    private var heldTaps = 0
    private var stopWaitingShizuku: (() -> Unit)? = null
    private var resumeJob: Job? = null

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            service = (binder as AudioEnhancerService.LocalBinder).getService()
            bound = true
            connectionState = ConnectionState.CONNECTED
            pushUiVisibility() // Batch 339: status UI terkini (onStart bisa lebih dulu dari koneksi)
            bassSupported = service?.isBassSupported() ?: true
            virtualizerSupported = service?.isVirtualizerSupported() ?: true
            loudnessSupported = service?.isLoudnessSupported() ?: true
            compressorSupported = service?.isCompressorSupported() ?: true
            bassStrengthSupported = service?.isBassStrengthSupported() ?: true
            virtualizerStrengthSupported = service?.isVirtualizerStrengthSupported() ?: true

            equalizerSupported = service?.isEqualizerSupported() ?: false
            val bandCount = service?.getEqualizerBandCount() ?: 0
            equalizerBandCount = bandCount
            service?.getEqualizerLevelRange()?.let { range ->
                equalizerLevelMin = range.getOrElse(0) { -1500 }
                equalizerLevelMax = range.getOrElse(1) { 1500 }
            }
            equalizerCenterFreqsHz = (0 until bandCount).map { service?.getEqualizerBandCenterFreqHz(it) ?: 0 }
            equalizerInitialLevels = (0 until bandCount).map { service?.getEqualizerBandLevel(it) ?: 0 }

            // Terapkan perubahan yang sempat tertunda selagi belum konek.
            pendingBass?.let { service?.setBassStrength(it) }; pendingBass = null
            pendingVirtualizer?.let { service?.setVirtualizerStrength(it) }; pendingVirtualizer = null
            pendingLoudness?.let { service?.setLoudnessGain(it) }; pendingLoudness = null
            pendingCompressor?.let { service?.setCompressorAmount(it) }; pendingCompressor = null
            pendingVocalFocus?.let { service?.setVocalFocus(it) }; pendingVocalFocus = null
            pendingClarity?.let { service?.setClarity(it) }; pendingClarity = null
            pendingOutputGain?.let { service?.setOutputGain(it) }; pendingOutputGain = null // Batch 340
            pendingEqualizerBands.forEach { (band, level) -> service?.setEqualizerBand(band.toShort(), level) }
            pendingEqualizerBands.clear()
            // Batch 189: nilai yang sempat tertahan di `eqLatestMb` saat service putus.
            if (eqLatestMb.isNotEmpty() || hasLatestSliderValues()) eqApplyKick.trySend(Unit)
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            bound = false
            service = null
            connectionState = ConnectionState.CONNECTING
        }
    }

    // Batch 162 (guard Battery & Background): UI terlihat atau tidak, diisi `MainActivity`
    // (`onStart` true / `onStop` false). WAJIB dideklarasi SEBELUM `init` di bawah — `viewModelScope`
    // (Main.immediate) menjalankan loop langsung di dalam init. Awal `true` = perilaku lama.
    private val uiActive = MutableStateFlow(true)

    /** Batch 339: bypass idle hanya boleh mulai saat UI tertutup, jadi service perlu tahu status UI (null = belum konek; didorong lagi saat konek). */
    private fun pushUiVisibility() {
        service?.setUiVisible(uiActive.value)
    }

    fun setUiActive(active: Boolean) {
        uiActive.value = active
        pushUiVisibility()
        // Batch 299: UI terlihat lagi -> cek update bila jeda sejak cek terakhir cukup (rilis baru yang terbit
        // saat app/Service tetap hidup di latar belakang kini ikut terdeteksi, bukan hanya saat app dibuka dari nol).
        if (active) autoCheckForUpdate("ui-aktif")
        if (active) scheduleHeldResume() // Batch 372: user kembali dari aplikasi Shizuku -> lanjutkan pemasangan yang ditahan
    }

    /** Batch 299: cek update OTOMATIS. Satu job pada satu waktu; dibatasi `UpdateCheckPolicy`; berjalan hanya
     *  selagi UI terlihat (`awaitUiActive`). Gagal dicoba ulang (maks `UpdateCheckPolicy.MAX_ATTEMPTS`, jeda
     *  bertambah) dan TIDAK PERNAH mengosongkan banner yang sudah tampil — hanya hasil "sudah terbaru" yang
     *  mengosongkannya (dulu `updateInfo = hasilCek` menimpa dengan null saat gagal, termasuk menimpa hasil
     *  cek manual yang kebetulan selesai lebih dulu). Batch 301: `reason` (init / ui-aktif) + alasan dilewati dan
     *  hasil tiap cek dicatat di logcat (tag `UpdateCheck`), jeda minimal diperpendek (30 dtk), dan respons
     *  rate-limit GitHub menahan cek otomatis sampai waktunya. */
    private fun autoCheckForUpdate(reason: String) {
        if (updateCheckJob?.isActive == true) {
            android.util.Log.i(UpdateCheckPolicy.LOG_TAG, "auto[$reason]: dilewati (cek sebelumnya masih berjalan)")
            return
        }
        if (manualUpdateCheckState == ManualUpdateCheckState.CHECKING) return
        val now = SystemClock.elapsedRealtime()
        if (!UpdateCheckPolicy.shouldCheck(lastUpdateCheckAtMs, lastUpdateCheckFailed, now, updateBackoffUntilMs)) {
            val ageSec = lastUpdateCheckAtMs?.let { (now - it) / 1000L } ?: -1L
            val backoffSec = (updateBackoffUntilMs - now).coerceAtLeast(0L) / 1000L
            android.util.Log.i(
                UpdateCheckPolicy.LOG_TAG,
                "auto[$reason]: dilewati (cek terakhir $ageSec dtk lalu, gagal=$lastUpdateCheckFailed, tahan rate-limit $backoffSec dtk)"
            )
            return
        }
        android.util.Log.i(UpdateCheckPolicy.LOG_TAG, "auto[$reason]: mulai cek")
        updateCheckJob = viewModelScope.launch {
            var attempt = 0
            while (true) {
                awaitUiActive()
                attempt++
                val result = UpdateManager.checkForUpdate(getApplication())
                val failed = recordUpdateCheck(result)
                val rateLimited = result is UpdateManager.CheckResult.RateLimited
                if (!failed || rateLimited || attempt >= UpdateCheckPolicy.MAX_ATTEMPTS) break
                delay(UpdateCheckPolicy.retryDelayMs(attempt))
            }
        }
    }

    /** Batch 299: terapkan hasil cek (otomatis maupun manual) + catat waktu/status untuk `UpdateCheckPolicy`.
     *  `Available` -> banner; `UpToDate` -> banner dikosongkan; `Failed`/`RateLimited` -> state banner TIDAK
     *  berubah. Mengembalikan true bila gagal. Batch 300: tanpa cabang `when` kosong (SpotBugs
     *  `UCF_USELESS_CONTROL_FLOW`). Batch 301: `RateLimited` menetapkan `updateBackoffUntilMs`; hasil dicatat di logcat. */
    private fun recordUpdateCheck(result: UpdateManager.CheckResult): Boolean {
        val now = SystemClock.elapsedRealtime()
        val failed = result is UpdateManager.CheckResult.Failed || result is UpdateManager.CheckResult.RateLimited
        if (!failed) adoptUpdateResult((result as? UpdateManager.CheckResult.Available)?.info)
        if (result is UpdateManager.CheckResult.Available) startSilentUpdate(result.info)
        if (result is UpdateManager.CheckResult.RateLimited) updateBackoffUntilMs = now + result.waitMs
        lastUpdateCheckFailed = failed
        lastUpdateCheckAtMs = now
        android.util.Log.i(UpdateCheckPolicy.LOG_TAG, "hasil: ${describeUpdateResult(result)}")
        return failed
    }

    private fun describeUpdateResult(result: UpdateManager.CheckResult): String = when (result) {
        is UpdateManager.CheckResult.Available -> "update tersedia (run ${result.info.runNumber}, banner ${if (updateDownloadProgress != null) "tetap, sedang mengunduh" else "diperbarui"})"
        UpdateManager.CheckResult.UpToDate -> "sudah versi terbaru"
        UpdateManager.CheckResult.Failed -> "gagal (alasan: lihat baris 'Cek update' sebelumnya)"
        is UpdateManager.CheckResult.RateLimited -> "dibatasi GitHub, cek otomatis ditahan ${result.waitMs / 1000L} dtk"
    }

    /** Batch 299: ganti `updateInfo` hanya bila TIDAK sedang mengunduh (info yang dipakai unduhan jangan
     *  berubah di tengah jalan). APK yang sudah terunduh milik rilis LAIN dibuang supaya tombol "Pasang
     *  Sekarang" tak memasang versi basi. */
    private fun adoptUpdateResult(info: UpdateManager.UpdateInfo?) {
        if (updateDownloadProgress != null) return
        if (info?.runNumber != updateInfo?.runNumber) downloadedApkFile = null
        updateInfo = info
    }

    /** Batch 162: dua loop polling di bawah dulu terus bangun (20x & 1x/detik) walau app sudah di
     *  background (ViewModel + proses tetap hidup selama Service jalan). Sekarang tiap iterasi
     *  SUSPEND di sini selagi UI tak terlihat — nol wake-up; lanjut otomatis begitu `onStart`. */
    private suspend fun awaitUiActive() {
        if (!uiActive.value) uiActive.first { it }
    }

    // Batch 58: loop polling `EffectState` — jalan terus selama ViewModel ini hidup
    // (viewModelScope otomatis di-cancel di onCleared, TIDAK perlu Job manual). Saat
    // `bound == false` (belum/putus konek), state dibiarkan apa adanya (nilai terakhir
    // yang diketahui) — bukan dipaksa balik UNAVAILABLE, supaya UI tidak berkedip ke
    // "gagal" cuma karena reconnect sesaat.
    init {
        viewModelScope.launch {
            while (true) {
                awaitUiActive()
                if (bound) {
                    bassEffectState = service?.bassState ?: AudioEnhancerService.EffectState.UNAVAILABLE
                    virtualizerEffectState = service?.virtualizerState ?: AudioEnhancerService.EffectState.UNAVAILABLE
                    loudnessEffectState = service?.loudnessState ?: AudioEnhancerService.EffectState.UNAVAILABLE
                    equalizerEffectState = service?.equalizerState ?: AudioEnhancerService.EffectState.UNAVAILABLE
                    compressorEffectState = service?.compressorState ?: AudioEnhancerService.EffectState.UNAVAILABLE
                    compressorReach = service?.compressorReach ?: CompressorReach.FULL // Batch 276
                    // Fase 0 item #9: deteksi route BARU (beda dari deskripsi terakhir yang
                    // sudah ditampilkan) — reset dismiss supaya perpindahan route BERIKUTNYA
                    // tetap muncul lagi walau user sudah dismiss route sebelumnya.
                    val currentRoute = service?.lastOutputRouteDescription
                    if (currentRoute != null && currentRoute != lastOutputRouteInfo) {
                        outputRouteInfoDismissed = false
                    }
                    lastOutputRouteInfo = currentRoute
                }
                delay(1000)
            }
        }
        // Cek update saat ViewModel ini dibuat; diulang tiap UI terlihat lagi (`setUiActive`) dan dicoba ulang
        // bila gagal — diam-diam, lihat `autoCheckForUpdate` (Batch 299) dan `UpdateCheckPolicy`.
        autoCheckForUpdate("init")

        // Batch 120: loop KEDUA, TERPISAH dari loop EffectState 1000ms di atas — delay
        // 1 detik terlalu lambat buat animasi bar spectrum yang butuh terlihat halus.
        // 50ms (~20fps) dipilih SEPADAN dengan capture rate Service (`getMaxCaptureRate()
        // / 2`, lihat AudioEnhancerService.attachVisualizer()) — polling lebih cepat dari
        // itu cuma buang siklus CPU tanpa data baru buat dibaca. PERTAMA KALI dipakai di
        // file ini — belum divalidasi runtime (NOT VERIFIED, sama seperti loop pertama
        // Batch 58 dulu sebelum tervalidasi).
        viewModelScope.launch {
            while (true) {
                awaitUiActive()
                if (bound) {
                    visualizerEffectState = service?.visualizerState ?: AudioEnhancerService.EffectState.UNAVAILABLE
                    if (visualizerEffectState == AudioEnhancerService.EffectState.ENABLED) {
                        // Batch 429: tiap tangkapan FFT = array baru; tulis state hanya bila ISI berubah (hening = tanpa gambar ulang).
                        val levels = service?.spectrumLevels
                        if (levels != null && !levels.contentEquals(spectrumLevels)) spectrumLevels = levels
                    }
                }
                delay(50)
            }
        }
    }

    /** Batch 120 (Fase 8E, part 1/2): dipanggil UI (Part 2, belum dikerjakan) setelah
     *  dialog sistem izin RECORD_AUDIO dijawab user (granted maupun ditolak) — no-op
     *  aman kalau service belum bound (state `visualizerEffectState` tetap UNAVAILABLE
     *  apa adanya, tersinkron ulang otomatis begitu service konek). */
    fun onRecordAudioPermissionResult() {
        service?.retryVisualizerPermission()
    }

    /** Bisa dipanggil ulang kapan saja (bukan cuma sekali) — misal dari tombol
     *  "Nyalakan Lagi" kalau service sempat di-stop lewat notifikasi sementara app masih kebuka. */
    fun startBoosterService() {
        AudioEnhancerService.requestStart(getApplication())
    }

    /** Coba bind ke service lagi. Dipanggil dari MainActivity.onCreate DAN dari tombol
     *  "Coba Lagi" — sengaja terpisah dari init{} supaya retry tidak ikut memicu ulang
     *  dialog izin notifikasi/baterai yang seharusnya cuma relevan di startup pertama
     *  (dialog itu tetap tanggung jawab MainActivity, bukan ViewModel). */
    fun attemptBindService() {
        connectionState = ConnectionState.CONNECTING
        // Batch 436: membuka app tidak menyalakan ulang Enhancer yang sudah dimatikan user; bind saja (layanan dibuat tanpa efek menyala).
        if (PrefsHelper.getUserWantsRunning(getApplication())) startBoosterService()
        val ctx: Context = getApplication()
        val intent = Intent(ctx, AudioEnhancerService::class.java)
        try {
            bindRequested = true
            val boundOk = ctx.bindService(intent, connection, Context.BIND_AUTO_CREATE)
            if (!boundOk) connectionState = ConnectionState.ERROR
        } catch (_: Exception) {
            connectionState = ConnectionState.ERROR
        }
    }

    fun setBass(value: Short) {
        if (bound) {
            latestBass.set(value) // Batch 279: last-write-wins, diterapkan worker (bukan di Main)
            eqApplyKick.trySend(Unit)
        } else pendingBass = value
    }

    fun setVirtualizer(value: Short) {
        if (bound) {
            latestVirtualizer.set(value) // Batch 279: last-write-wins, diterapkan worker (bukan di Main)
            eqApplyKick.trySend(Unit)
        } else pendingVirtualizer = value
    }

    fun setLoudness(value: Float) {
        if (bound) {
            latestLoudness.set(value) // Batch 279: last-write-wins, diterapkan worker (bukan di Main)
            eqApplyKick.trySend(Unit)
        } else pendingLoudness = value
    }

    fun setCompressor(value: Int) {
        if (bound) {
            latestCompressor.set(value) // Batch 279: last-write-wins, diterapkan worker (bukan di Main)
            eqApplyKick.trySend(Unit)
        } else pendingCompressor = value
    }

    fun setVocalFocus(value: Int) {
        if (bound) {
            latestVocalFocus.set(value) // Batch 279: last-write-wins, diterapkan worker (bukan di Main)
            eqApplyKick.trySend(Unit)
        } else pendingVocalFocus = value
    }

    fun setClarity(value: Int) {
        if (bound) {
            latestClarity.set(value) // Batch 282: pola B279 (last-write-wins, diterapkan worker, bukan di Main)
            eqApplyKick.trySend(Unit)
        } else pendingClarity = value
    }

    fun setOutputGain(value: Int) {
        if (bound) {
            latestOutputGain.set(value) // Batch 340: pola B279 (last-write-wins, diterapkan worker, bukan di Main)
            eqApplyKick.trySend(Unit)
        } else pendingOutputGain = value
    }

    fun setEqualizerBand(band: Int, level: Short) {
        if (bound) {
            eqLatestMb[band] = level
            eqApplyKick.trySend(Unit)
        } else pendingEqualizerBands[band] = level
    }

    /** Batch 62 (roadmap Fase 0 #4 lanjutan): surface `AudioEnhancerService.
     *  retryControlAcquisition()` (Batch 61, sebelumnya cuma fungsi Service menggantung
     *  tanpa pemanggil sama sekali) ke tombol UI di `ControlRecoveryBanner` (BoosterScreen).
     *  Panggilan langsung/synchronous (BUKAN suspend) — service ini `bindService` SAMA
     *  PROSES lewat `LocalBinder`, bukan IPC lintas proses, jadi aman dipanggil dari
     *  Compose click handler persis seperti setBass/setVirtualizer di atas. Return value
     *  diteruskan apa adanya: `true` cuma berarti "ada effect yang di-retry", BUKAN jaminan
     *  effect itu benar-benar berhasil dapat kontrol lagi (arbitration priority Android di
     *  luar kendali app) — hasil sebenarnya baru kelihatan dari polling `EffectState` 1 detik
     *  yang sudah ada di init{} atas, bukan dari return value ini. Kalau belum `bound`, return
     *  `false` (tidak ada apa-apa buat di-retry, tombol ini sengaja cuma muncul saat CONNECTED). */
    fun retryControlAcquisition(): Boolean {
        return if (bound) service?.retryControlAcquisition() ?: false else false
    }

    /** Tombol "Unduh & Pasang" di UpdateBanner (BoosterScreen). Unduh (chunk streaming,
     *  lihat UpdateManager.downloadApk) lalu LANGSUNG trigger intent instalasi begitu
     *  selesai — dipersepsikan user sebagai 1 aksi ("update langsung"), bukan 2 langkah
     *  terpisah. Kalau gagal unduh, `updateDownloadFailed` dinyalakan buat UI tampilkan
     *  snackbar (BEDA dari checkForUpdate() yang menelan kegagalan diam-diam — ini
     *  dipicu eksplisit oleh tap user, jadi kegagalannya WAJIB kelihatan). */
    fun downloadAndInstallUpdate() {
        val info = updateInfo ?: return
        if (updateDownloadProgress != null || silentInstalling || updateInstalling) return // sudah jalan, jangan dobel
        silentUpdateJob?.cancel() // Batch 367: ketukan user menang atas pembaruan senyap yang masih menunggu UI tertutup
        resumeJob?.cancel()
        viewModelScope.launch {
            updateDownloadFailed = false
            updateDownloadProgress = 0f
            try {
                val file = obtainApk(info)
                downloadedApkFile = file
                updateDownloadProgress = null // Batch 413: unduhan selesai (atau cache dipakai): jangan tertahan di "Mengunduh n%" selagi memasang
                installUpdateApk(file)
            } catch (e: CancellationException) {
                throw e // Batch 335: pembatalan coroutine bukan "unduhan gagal" (tak boleh menyalakan snackbar gagal)
            } catch (_: Exception) {
                updateDownloadFailed = true
            } finally {
                updateDownloadProgress = null
            }
        }
    }

    /** Tombol "Pasang Sekarang" yang muncul setelah unduhan sukses — dipakai kalau
     *  user sempat dismiss layar installer sistem yang otomatis terbuka di
     *  `downloadAndInstallUpdate()`, supaya bisa coba lagi TANPA unduh ulang APK yang
     *  sudah ada di cache. */
    fun reinstallDownloadedUpdate() {
        val file = downloadedApkFile ?: return
        if (silentInstalling || updateInstalling) return
        silentUpdateJob?.cancel()
        resumeJob?.cancel()
        viewModelScope.launch { installUpdateApk(file) }
    }

    /** Batch 344 (request user: pop-up pemasangan update dilewati lewat Shizuku): bila Shizuku hidup dan Boomly diberi izin, APK dipasang
     *  diam-diam lewat `pm install` (tanpa dialog installer sistem; app dimulai ulang oleh sistem lewat MY_PACKAGE_REPLACED seperti biasa).
     *  Batch 369 (request user: 'paket sudah diunduh tapi tetap pakai konfirmasi lama'): Shizuku yang hidup + berizin tetapi pemasangan gagal
     *  TIDAK lagi langsung membuka installer sistem; gagal pertama = diulang sekali otomatis, lalu snackbar gagal (banner tetap, tombol bisa
     *  diketuk lagi). Hanya bila berkas yang SAMA gagal lagi pada ketukan berikutnya, installer sistem dibuka sebagai jalan keluar agar update
     *  tak buntu. Shizuku tak hidup/izin ditolak/berkas bukan APK Boomly = langsung installer sistem (perilaku lama). */
    private suspend fun installUpdateApk(file: File) {
        // Batch 413: SATU tempat untuk penanda "sedang memasang" (dipakai tombol Unduh & Pasang maupun Pasang Sekarang); disetel sinkron sebelum
        // suspend pertama supaya UI langsung berganti, dan selalu dilepas (gagal/batal/ditahan) di finally.
        updateInstalling = true
        try {
            installUpdateApkNow(file)
        } finally {
            updateInstalling = false
        }
    }

    private suspend fun installUpdateApkNow(file: File) {
        val result = installViaShizukuWithRetry(file, promptForPermission = true)
        if (result == SilentInstallResult.INSTALLED) {
            shizukuFailedApk = null
            releaseHold()
            return
        }
        if (result != SilentInstallResult.FAILED && shizukuInstalledButNotReady(result)) {
            holdOrEscape(file)
            return
        }
        explainShizukuResult(result)
        when (result) {
            SilentInstallResult.INSTALLED -> Unit
            SilentInstallResult.FAILED -> {
                if (shizukuFailedApk == file.absolutePath) {
                    shizukuFailedApk = null
                    UpdateManager.installApk(getApplication(), file)
                } else {
                    shizukuFailedApk = file.absolutePath
                    updateDownloadFailed = true
                }
            }
            SilentInstallResult.UNAVAILABLE, SilentInstallResult.DENIED -> UpdateManager.installApk(getApplication(), file)
        }
    }

    /** Batch 372 (hipotesis user: sesudah HP restart Shizuku belum diaktifkan, jadi pasang senyap gagal total): aplikasi Shizuku TERPASANG tetapi
     *  server mati atau izin Boomly belum ada. UNAVAILABLE padahal Shizuku siap (berkas bukan APK Boomly) tidak termasuk. */
    private suspend fun shizukuInstalledButNotReady(result: SilentInstallResult): Boolean {
        if (!ShizukuInstaller.shizukuAppInstalled(getApplication())) return false
        return result == SilentInstallResult.DENIED || !withContext(Dispatchers.IO) { ShizukuInstaller.readyWithoutPrompt() }
    }

    /** Batch 372: JANGAN buka dialog installer sistem; tahan APK yang sudah terunduh dan tunggu Shizuku aktif (lanjut otomatis). Ketukan
     *  Pasang KEDUA selagi masih belum siap = jalan keluar ke installer sistem (update tak boleh buntu). */
    private fun holdOrEscape(file: File) {
        if (heldApk != null && heldTaps >= 1) {
            releaseHold()
            UpdateManager.installApk(getApplication(), file)
            return
        }
        holdForShizuku(file)
        heldTaps = 1
        val app = getApplication<Application>()
        android.util.Log.i(SilentUpdatePolicy.LOG_TAG, "pasang manual ditahan: ${ShizukuInstaller.lastDetail}")
        android.widget.Toast.makeText(
            app,
            app.getString(R.string.update_install_held_message, ShizukuInstaller.lastDetail.take(160)),
            android.widget.Toast.LENGTH_LONG
        ).show()
    }

    private fun holdForShizuku(file: File) {
        heldApk = file
        if (stopWaitingShizuku == null) {
            stopWaitingShizuku = ShizukuInstaller.listenServerStarted { scheduleHeldResume() }
        }
    }

    private fun releaseHold() {
        heldApk = null
        heldTaps = 0
        stopWaitingShizuku?.invoke()
        stopWaitingShizuku = null
        resumeJob?.cancel()
    }

    /** Batch 372: server Shizuku hidup, atau UI terlihat lagi -> coba pasang APK yang ditahan (satu job sekali jalan). */
    private fun scheduleHeldResume() {
        if (heldApk == null || resumeJob?.isActive == true || silentInstalling) return
        resumeJob = viewModelScope.launch { resumeHeldInstall() }
    }

    /** Batch 372: lanjutkan pemasangan APK yang ditahan. Hanya bila Shizuku siap tanpa dialog. Bila user BELUM mengetuk Pasang (penahanan dari
     *  unduhan otomatis), tunggu UI tertutup dulu seperti `SilentUpdatePolicy`; bila sudah mengetuk, pasang sekarang. Gagal = tetap ditahan. */
    private suspend fun resumeHeldInstall() {
        val file = heldApk ?: return
        if (!withContext(Dispatchers.IO) { ShizukuInstaller.readyWithoutPrompt() }) return
        if (heldTaps == 0) uiActive.first { SilentUpdatePolicy.mayInstallNow(it) }
        silentInstalling = true
        try {
            val result = installViaShizukuWithRetry(file, promptForPermission = false)
            android.util.Log.i(SilentUpdatePolicy.LOG_TAG, "lanjutan pemasangan yang ditahan = $result (${ShizukuInstaller.lastDetail})")
            if (result == SilentInstallResult.INSTALLED) releaseHold()
        } finally {
            silentInstalling = false
        }
    }

    /** Batch 372: pakai APK yang sudah terunduh utuh di cache bila ada (tanpa unduh ulang), selain itu unduh dan tampilkan progres. */
    private suspend fun obtainApk(info: UpdateManager.UpdateInfo): File {
        val cached = withContext(Dispatchers.IO) { UpdateManager.reusableDownload(getApplication(), info) }
        if (cached != null) {
            android.util.Log.i(SilentUpdatePolicy.LOG_TAG, "run ${info.runNumber}: memakai unduhan yang sudah ada, tanpa unduh ulang")
            return cached
        }
        return UpdateManager.downloadApk(getApplication(), info) { progress -> updateDownloadProgress = progress }
    }

    /** Batch 371 (diagnosis di layar, request user: masalah pasang senyap berulang tanpa bukti): Toast berisi alasan Shizuku tak memasang
     *  (server mati / izin belum ada / keluaran `pm`), muncul HANYA pada ketukan manual; jalur senyap tetap diam (cukup log). */
    private fun explainShizukuResult(result: SilentInstallResult) {
        val app = getApplication<Application>()
        val detail = ShizukuInstaller.lastDetail.take(160)
        android.util.Log.i(SilentUpdatePolicy.LOG_TAG, "manual: hasil=$result alasan='$detail'")
        val text = app.getString(
            if (result == SilentInstallResult.FAILED) R.string.update_install_reason_failed else R.string.update_install_reason_fallback,
            detail
        )
        android.widget.Toast.makeText(app, text, android.widget.Toast.LENGTH_LONG).show()
    }

    /** Batch 369: `ShizukuInstaller.install` dengan SATU kali ulang bila hasilnya `FAILED` (layanan shell baru bangun/lambat tersambung,
     *  `pm install` terputus sesaat). `UNAVAILABLE`/`DENIED` tidak diulang (bukan galat sementara). Jalur manual dan senyap memakai ini. */
    private suspend fun installViaShizukuWithRetry(file: File, promptForPermission: Boolean): SilentInstallResult {
        val first = ShizukuInstaller.install(getApplication(), file, promptForPermission)
        if (first != SilentInstallResult.FAILED) return first
        android.util.Log.w(SilentUpdatePolicy.LOG_TAG, "pemasangan lewat Shizuku gagal, mengulang sekali dalam $SHIZUKU_INSTALL_RETRY_DELAY_MS ms")
        delay(SHIZUKU_INSTALL_RETRY_DELAY_MS)
        return ShizukuInstaller.install(getApplication(), file, promptForPermission)
    }

    fun dismissUpdateDownloadFailed() {
        updateDownloadFailed = false
    }

    /** Batch 367 (request user: "silent update otomatis pasca instalasi paket, tanpa konfirmasi lagi"): rilis baru terdeteksi (cek otomatis
     *  maupun manual) -> bila Shizuku hidup DAN sudah diberi izin, APK diunduh sendiri, lalu dipasang `pm install -r` begitu UI tak terlihat
     *  (proses app dimatikan sistem saat pemasangan; `BootReceiver` MY_PACKAGE_REPLACED menghidupkan service lagi). TANPA dialog izin,
     *  TANPA installer sistem, TANPA snackbar gagal: gagal = diam + log (tag `SilentUpdate`), banner/tombol manual tetap tersedia.
     *  Tiap rilis dicoba SEKALI per proses (`silentTriedRun`), jadi pemasangan yang terus gagal tak mengunduh ulang tiap cek. */
    private fun startSilentUpdate(info: UpdateManager.UpdateInfo) {
        if (silentInstalling || silentUpdateJob?.isActive == true || updateDownloadProgress != null) return
        if (!SilentUpdatePolicy.shouldStart(info.runNumber, silentTriedRun)) return
        silentUpdateJob = viewModelScope.launch {
            val ready = withContext(Dispatchers.IO) { ShizukuInstaller.readyWithoutPrompt() }
            if (!ready && !ShizukuInstaller.shizukuAppInstalled(getApplication())) {
                android.util.Log.i(SilentUpdatePolicy.LOG_TAG, "run ${info.runNumber}: Shizuku tak terpasang, pembaruan senyap dilewati")
                return@launch
            }
            silentTriedRun = info.runNumber
            val file = downloadSilently(info) ?: return@launch
            if (updateInfo?.runNumber == info.runNumber) downloadedApkFile = file
            if (!ready) {
                // Batch 372: Shizuku terpasang tetapi belum aktif (mis. HP baru restart): APK sudah terunduh, tahan; lanjut otomatis saat server hidup.
                holdForShizuku(file)
                android.util.Log.i(SilentUpdatePolicy.LOG_TAG, "run ${info.runNumber}: terunduh, Shizuku belum aktif: ditahan sampai server hidup")
                return@launch
            }
            android.util.Log.i(SilentUpdatePolicy.LOG_TAG, "run ${info.runNumber}: terunduh, menunggu UI tertutup untuk memasang")
            uiActive.first { SilentUpdatePolicy.mayInstallNow(it) }
            installSilently(info, file)
        }
    }

    /** Unduh tanpa memunculkan galat ke user (beda dari `downloadAndInstallUpdate`); progres tetap tampil di banner. null = gagal (dicatat). */
    private suspend fun downloadSilently(info: UpdateManager.UpdateInfo): File? {
        updateDownloadProgress = 0f
        return try {
            obtainApk(info)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.w(SilentUpdatePolicy.LOG_TAG, "run ${info.runNumber}: unduhan senyap gagal", e)
            null
        } finally {
            updateDownloadProgress = null
        }
    }

    private suspend fun installSilently(info: UpdateManager.UpdateInfo, file: File) {
        silentInstalling = true
        try {
            val result = installViaShizukuWithRetry(file, promptForPermission = false)
            android.util.Log.i(SilentUpdatePolicy.LOG_TAG, "run ${info.runNumber}: pemasangan senyap = $result")
        } finally {
            silentInstalling = false
        }
    }

    /** Tombol "Cek Update Sekarang" di SettingsScreen (Batch 73). Guard dobel-tap:
     *  diam kalau masih CHECKING. Kalau ketemu update, `updateInfo` (state yang sudah
     *  ada) ikut di-set — UpdateBanner di BoosterScreen otomatis muncul begitu user
     *  balik ke layar utama, TANPA duplikasi UI unduh/pasang di sini. Lihat
     *  `UpdateManager.checkForUpdateManual` soal kenapa exception WAJIB kelihatan
     *  (beda dari `checkForUpdate()` otomatis di init{}, yang menelan kegagalan). */
    fun checkForUpdateManually() {
        if (manualUpdateCheckState == ManualUpdateCheckState.CHECKING) return
        manualUpdateCheckState = ManualUpdateCheckState.CHECKING
        viewModelScope.launch {
            try {
                // Batch 74 (bugfix): dulu `result != null` doang — HTTP gagal (rate-limit
                // dkk) balik null dari UpdateManager PERSIS SAMA kayak "sudah terbaru",
                // jadi user lihat "Sudah versi terbaru" walau ceknya sendiri gagal total.
                // Sekarang 3 kondisi dibedakan eksplisit lewat UpdateManager.CheckResult.
                // Batch 299: hasil diterapkan lewat `recordUpdateCheck` (sama dengan cek otomatis).
                val result = UpdateManager.checkForUpdateManual(getApplication())
                recordUpdateCheck(result)
                manualUpdateCheckState = when (result) {
                    is UpdateManager.CheckResult.Available -> ManualUpdateCheckState.FOUND
                    UpdateManager.CheckResult.UpToDate -> ManualUpdateCheckState.UP_TO_DATE
                    UpdateManager.CheckResult.Failed, is UpdateManager.CheckResult.RateLimited -> ManualUpdateCheckState.ERROR
                }
            } catch (e: CancellationException) {
                throw e // Batch 335: dibatalkan (ViewModel dibuang) bukan "cek gagal"; state tak ikut ditulis
            } catch (_: Exception) {
                lastUpdateCheckFailed = true
                lastUpdateCheckAtMs = SystemClock.elapsedRealtime()
                manualUpdateCheckState = ManualUpdateCheckState.ERROR
            }
        }
    }

    override fun onCleared() {
        if (bindRequested) {
            bindRequested = false
            try {
                getApplication<Application>().unbindService(connection)
            } catch (e: IllegalArgumentException) {
                // Koneksi memang tak terdaftar (bindService ditolak sistem) — tak ada yang perlu dilepas.
                android.util.Log.w("BoosterViewModel", "unbindService: koneksi tak terdaftar", e)
            }
        }
        bound = false
        service = null
        stopWaitingShizuku?.invoke() // Batch 372: lepas pendengar binder Shizuku (objek statis) agar ViewModel tak bocor
        stopWaitingShizuku = null
        super.onCleared()
    }

    private companion object {
        /** Batch 367: rilis terakhir yang sudah dicoba dipasang senyap; milik PROSES (bertahan walau ViewModel dibuat ulang). */
        @Volatile
        var silentTriedRun = 0

        /** Batch 369: jeda sebelum pemasangan Shizuku diulang sekali setelah gagal. */
        const val SHIZUKU_INSTALL_RETRY_DELAY_MS = 1_500L
    }
}

/**
 * Batch 421: pilihan fase warna Aurora Borealis sebagai bitmask 4 bit (bit n = Fase n). Murni (tanpa Android) supaya bisa dites JVM.
 * Semua bit = berganti di 4 fase; tepat 1 bit = terkunci; beberapa bit = berganti hanya di antara fase yang menyala. Tak pernah kosong.
 */
internal object BorealPhaseMask {
    const val ALL = 0b1111
    private const val COUNT = 4

    /** Buang bit di luar 4 fase; kosong = semua fase. */
    fun normalize(mask: Int): Int = (mask and ALL).let { if (it == 0) ALL else it }

    fun contains(mask: Int, phase: Int): Boolean = ((normalize(mask) shr phase.mod(COUNT)) and 1) == 1

    fun count(mask: Int): Int = Integer.bitCount(normalize(mask))

    /** Fase menyala terkecil (dipakai start dingin dan kunci Reduced Motion). */
    fun first(mask: Int): Int = (0 until COUNT).first { contains(mask, it) }

    /** Nyalakan/matikan [phase]; mematikan fase terakhir diabaikan (minimal satu menyala). */
    fun toggle(mask: Int, phase: Int): Int {
        val current = normalize(mask)
        val toggled = current xor (1 shl phase.mod(COUNT))
        return if ((toggled and ALL) == 0) current else toggled
    }

    /** Fase menyala berikutnya setelah [current], melingkar; hanya satu menyala = tetap di situ. */
    fun next(current: Int, mask: Int): Int {
        val normalized = normalize(mask)
        for (step in 1..COUNT) {
            val candidate = (current.mod(COUNT) + step) % COUNT
            if (contains(normalized, candidate)) return candidate
        }
        return first(normalized)
    }
}
