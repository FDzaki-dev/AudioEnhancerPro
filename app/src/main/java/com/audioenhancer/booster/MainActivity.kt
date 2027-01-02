package com.audioenhancer.booster

// Batch 16: God Activity split (audit High-priority item #1) — MainActivity.kt dipecah
// jadi 3 file (lihat BoosterScreen.kt, SkeuomorphicComponents.kt).
// Batch 17 (audit High #2): state+business logic seputar koneksi AudioEnhancerService
// (dulu ada di class ini) DIPINDAH ke BoosterViewModel.kt (plain AndroidViewModel).
// MainActivity.kt sekarang CUMA: lifecycle Activity, permission launcher, handling
// shortcut Intent, dan glue ke ViewModel + BoosterScreen(). `ConnectionState` enum juga
// PINDAH ke `BoosterViewModel.ConnectionState` (dulu nested di sini).
// Batch 18 sempat pasang Hilt DI di sini (@AndroidEntryPoint) — DICABUT lagi di Batch 49
// (lihat CHANGELOG.md v1.86.0, kapt/Hilt ternyata dead weight buat compile time, cuma
// buat 1 titik inject sepele yang AndroidViewModel sudah handle sendiri tanpa DI
// framework apapun). `by viewModels()` di bawah sekarang pakai default factory AndroidX
// biasa (SavedStateViewModelFactory), TIDAK butuh anotasi Activity apapun lagi.
// State yang TETAP di sini (SENGAJA tidak dipindah ke ViewModel): notification
// permission (butuh ActivityResultLauncher, API Activity-only) & shortcut preset name
// (butuh Intent dari Activity) — dua-duanya inheren terikat ke lifecycle/API Activity,
// bukan business logic audio yang reusable.

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer

class MainActivity : ComponentActivity() {

    private val viewModel: BoosterViewModel by viewModels()

    private var notificationPermissionGranted by mutableStateOf(true)

    // Batch 171 (port konfigurasi baterai LagFix): DUA status terpisah — dikecualikan dari optimasi baterai
    // vs dibatasi di latar belakang (`isBackgroundRestricted`, API 28+). Dibaca ulang tiap onResume supaya
    // ikut berubah begitu user kembali dari Pengaturan.
    private var batteryUnrestricted by mutableStateOf(true)
    private var backgroundRestricted by mutableStateOf(false)

    // Diisi kalau app dibuka lewat App Shortcut (long-press ikon launcher) yang nunjuk
    // ke preset custom tertentu. BoosterScreen yang nge-apply beneran (butuh akses ke
    // service/pending-buffer di dalam Compose), di sini cuma nampung nama presetnya.
    private var shortcutCustomPresetName by mutableStateOf<String?>(null)

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> notificationPermissionGranted = granted }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            notificationPermissionGranted = granted
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    /** Dipanggil dari onCreate (cold start) & onNewIntent (app udah kebuka, launchMode
     *  singleTop) — dua-duanya bisa terjadi tergantung app lagi jalan atau enggak
     *  pas shortcut di-tap. Toggle langsung dieksekusi di sini (gak butuh Compose),
     *  preset custom cuma "dititip" ke state, BoosterScreen yang eksekusi beneran. */
    private fun handleShortcutIntent(intent: Intent?) {
        intent ?: return
        when (intent.getStringExtra(ShortcutHelper.EXTRA_ACTION)) {
            ShortcutHelper.ACTION_TOGGLE -> {
                if (AudioEnhancerService.isRunning) AudioEnhancerService.requestStop(this)
                else AudioEnhancerService.requestStart(this)
                ShortcutHelper.reportUsed(this, ShortcutHelper.ID_TOGGLE)
            }
        }
        intent.getStringExtra(ShortcutHelper.EXTRA_CUSTOM_PRESET_NAME)?.let { name ->
            shortcutCustomPresetName = name
            ShortcutHelper.reportUsed(this, ShortcutHelper.customPresetShortcutId(name))
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShortcutIntent(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Latar window bawaan tema sistem tak pernah terlihat (Compose menutup seluruh layar): buang supaya tak digambar ulang tiap frame.
        window.setBackgroundDrawable(null)
        requestNotificationPermissionIfNeeded()

        requestIgnoreBatteryOptimizations()
        // Batch 156: Intent shortcut tetap jadi `intent` Activity setelah recreate (rotasi, dark
        // mode, process death) — tanpa guard ini toggle/preset custom dieksekusi ulang. Hanya saat
        // launch baru (savedInstanceState == null); shortcut berikutnya masuk lewat onNewIntent.
        // Batch 312: bind/start layanan (+ shortcut; urutan LAMA dipertahankan: bind dulu, baru toggle, supaya toggle-stop tidak dibatalkan start)
        // dijalankan SESUDAH frame pertama digambar: Service.onCreate/attachEffects (±80 ms) tak lagi menunda frame pertama. Intent diambil sekarang.
        val launchIntent = intent
        FirstDrawGate.runAfterFirstDraw(window.decorView, isAlive = { !isDestroyed }) { _ ->
            viewModel.attemptBindService()
            if (savedInstanceState == null) handleShortcutIntent(launchIntent)
        }

        RetroScreen.load(this)
        setContent {
            var useDynamicColor by remember { mutableStateOf(PrefsHelper.getUseDynamicColor(this@MainActivity)) }
            // Batch 36: switch sistem desain baru (AMOLED Glass <-> Radical Literal
            // Skeuomorphism), TERPISAH dari Material You (useDynamicColor di atas) &
            // dari themeMode lama (dead code sejak Batch 31, tetap tidak dipakai).
            var appThemeStyleKey by remember { mutableStateOf(PrefsHelper.getAppThemeStyle(this@MainActivity)) }
            // Batch 38: tambah varian ke-3 SKEUOMORPHISM (`when`, bukan lagi if/else
            // 2-cabang) — String persistence sudah didesain sejak Batch 36 buat
            // nampung >2 varian, jadi cukup nambah 1 cabang di sini.
            // Batch 43: +varian ke-4 STUDIO_EQ, cabang ke-3.
            val appThemeStyle = when (appThemeStyleKey) {
                PrefsHelper.APP_THEME_RADICAL_SKEUO -> AppThemeStyle.RADICAL_SKEUO
                PrefsHelper.APP_THEME_SKEUOMORPHISM -> AppThemeStyle.SKEUOMORPHISM
                PrefsHelper.APP_THEME_STUDIO_EQ -> AppThemeStyle.STUDIO_EQ
                PrefsHelper.APP_THEME_SERENE_M3 -> AppThemeStyle.SERENE_M3
                PrefsHelper.APP_THEME_OLD_MONEY -> AppThemeStyle.OLD_MONEY
                PrefsHelper.APP_THEME_SPACE -> AppThemeStyle.SPACE
                PrefsHelper.APP_THEME_AURORA_BOREALIS -> AppThemeStyle.AURORA_BOREALIS
                PrefsHelper.APP_THEME_RETRO_HARDWARE -> AppThemeStyle.RETRO_HARDWARE
                PrefsHelper.APP_THEME_SYNTHWAVE_NOIR -> AppThemeStyle.SYNTHWAVE_NOIR
                PrefsHelper.APP_THEME_SUBZERO_CARTOGRAPHY -> AppThemeStyle.SUBZERO_CARTOGRAPHY
                else -> AppThemeStyle.AMOLED_GLASS
            }
            // Batch 31: WAJIB dark-mode — tidak ada lagi themeMode/isSystemInDarkTheme
            // branching (neumorphism + light theme dicabut total). Status bar/nav bar
            // ikon di-set gelap (kontras di atas base gelap) sekali saja, tidak perlu
            // SideEffect resync karena darkTheme tidak lagi bisa berubah runtime.
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = appThemeStyle == AppThemeStyle.STUDIO_EQ
                controller.isAppearanceLightNavigationBars = appThemeStyle == AppThemeStyle.STUDIO_EQ
            }

            AudioEnhancerTheme(useDynamicColor = useDynamicColor, themeStyle = appThemeStyle, auroraPhase = viewModel.auroraPhase) {
                SideEffect { FrameStats.label = appThemeStyle.name } // Batch 332: label tema di bagian "frame UI" ekspor
                // Batch 37: root background sekarang gradient (bukan flat solid) —
                // glassmorphism butuh backdrop bervariasi supaya kartu kaca di atasnya
                // kebaca sebagai kaca. Batch 38: varian ke-3 BUKAN glass (gak butuh
                // backdrop vivid buat efek translucency), pakai gradient netral sendiri
                // (`NeumoScreenBackgroundBrush`, Batch 46: rename dari
                // `SkeuoScreenBackgroundBrush` — varian ke-3 sekarang Neumorphism, bukan
                // Skeuomorphism lagi) — konsisten sama bahasa desain soft-UI-nya, bukan
                // biru. Batch 43: +cabang STUDIO_EQ -> StudioEqScreenBackgroundBrush
                // (gradient netral gelap studio, bukan biru midnight/gunmetal varian lain).
                val screenBrush = when (appThemeStyle) {
                    AppThemeStyle.RADICAL_SKEUO -> AuroraScreenBackgroundBrush
                    AppThemeStyle.SKEUOMORPHISM -> NeumoScreenBackgroundBrush
                    AppThemeStyle.STUDIO_EQ -> StudioEqScreenBackgroundBrush
                    AppThemeStyle.SERENE_M3 -> SereneScreenBackgroundBrush
                    AppThemeStyle.OLD_MONEY -> OldMoneyScreenBackgroundBrush
                    AppThemeStyle.SPACE -> SpaceScreenBackgroundBrush
                    AppThemeStyle.AURORA_BOREALIS -> BorealScreenBackgroundBrush
                    AppThemeStyle.RETRO_HARDWARE -> RetroScreen.preset.brush
                    AppThemeStyle.SYNTHWAVE_NOIR -> SynthwaveScreenBackgroundBrush
                    AppThemeStyle.SUBZERO_CARTOGRAPHY -> SubzeroScreenBackgroundBrush
                    else -> ScreenBackgroundBrush
                }
                // Batch 352: latar tema Space (gradien + kosmos + butiran) = satu layer luring di Box SAUDARA di belakang konten
                // (`SpaceBackdropLayer`), bukan modifier di Surface yang digambar ulang tiap frame scroll. Tema lain: latar tetap di Surface
                // seperti sebelumnya. `safeDrawingPadding()` pindah ke Box isi (efek tata letak sama); struktur pohon SAMA untuk semua tema
                // supaya ganti tema tidak mereset state layar (tab terpilih, posisi scroll).
                val cachedBackdrop = appThemeStyle == AppThemeStyle.SPACE
                val backdropGrain = LocalSkeuTokens.current.depth?.backdropGrain ?: 0f
                // Batch 379 (keluhan user: gulir telat mengikuti jari; log 19 Des 2026 Old Money 60 Hz: gpu p50 13,1 ms, total p50 18,1 ms, 71% frame > 16,7 ms,
                // UI thread hanya 0,5 ms = masih GPU-bound): tema berkedalaman selain Space juga menggambar gradien layar penuh + butiran layar penuh
                // (2 lapis layar penuh, butiran ber-alpha) di TIAP frame scroll. Kini satu layer luring seperti Space (`FlatBackdropLayer`).
                // Batch 391 (Aurora Borealis Fase 2): kanvas ramai statis (bintang + kisi) = layer luring sendiri `BorealBackdropLayer`.
                val auroraBackdrop = appThemeStyle == AppThemeStyle.AURORA_BOREALIS
                val synthBackdrop = appThemeStyle == AppThemeStyle.SYNTHWAVE_NOIR
                val subzeroBackdrop = appThemeStyle == AppThemeStyle.SUBZERO_CARTOGRAPHY
                val flatCachedBackdrop = !cachedBackdrop && !auroraBackdrop && !synthBackdrop && !subzeroBackdrop && LocalSkeuTokens.current.depth != null
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (cachedBackdrop || flatCachedBackdrop || auroraBackdrop || synthBackdrop || subzeroBackdrop) {
                                Modifier
                            } else {
                                // B182: butiran latar kulit gelap (Old Money). B187: ikut SEMUA tema yang punya profil
                                // kedalaman (`depth != null`); kekuatannya = `depth.backdropGrain` per tema.
                                Modifier
                                    .background(screenBrush)
                                    .then(
                                        LocalSkeuTokens.current.depth.let { d ->
                                            if (d != null) Modifier.skeuBackdropGrain(d.backdropGrain) else Modifier
                                        }
                                    )
                            }
                        ),
                    color = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onBackground
                ) {
                  Box(Modifier.fillMaxSize()) {
                    if (cachedBackdrop) SpaceBackdropLayer(screenBrush, backdropGrain)
                    if (flatCachedBackdrop) FlatBackdropLayer(screenBrush, backdropGrain)
                    if (auroraBackdrop) BorealBackdropLayer(screenBrush, backdropGrain)
                    if (synthBackdrop) SynthwaveBackdropLayer(screenBrush)
                    if (subzeroBackdrop) SubzeroBackdropLayer(screenBrush)
                    Box(Modifier.fillMaxSize().safeDrawingPadding()) {
                    RetroChassisShell(appThemeStyle == AppThemeStyle.RETRO_HARDWARE, Modifier.fillMaxSize()) {
                    // Batch 149: rememberSaveable — rotasi layar (Activity di-recreate, manifest tanpa
                    // configChanges) tidak lagi mereset layar Bantuan/Onboarding & Settings ke layar utama.
                    var showOnboarding by rememberSaveable {
                        mutableStateOf(!PrefsHelper.isOnboardingDone(this@MainActivity))
                    }
                    // Batch 73: layar Settings baru (entry point cek-update manual) —
                    // pola tri-state SAMA seperti showOnboarding di atas (cuma 1 yang
                    // boleh true), ditaruh terpisah (bukan enum) supaya diff minimal
                    // terhadap showOnboarding yang sudah ada & battle-tested.
                    var showSettings by rememberSaveable { mutableStateOf(false) }
                    // Batch 74: FIX regresi gesture back — SettingsScreen (Batch 73) punya
                    // tombol panah-balik eksplisit, tapi system back gesture/tombol TIDAK
                    // diintersep sama sekali sebelum ini, jadi malah nutup TOTAL app (0
                    // BackHandler ada di manapun di project ini sebelum baris ini). SENGAJA
                    // CUMA showSettings yang di-guard di sini — showOnboarding TIDAK
                    // disentuh: itu forced first-run flow, ngasih BackHandler generik ke
                    // situ resikonya user bisa skip onboarding pertama tanpa lihat semua
                    // halaman cuma modal gesture back, beda kelas masalah dari regresi yang
                    // dilaporkan (yang eksplisit soal Settings).
                    BackHandler(enabled = showSettings) { showSettings = false }

                    if (showOnboarding) {
                        OnboardingScreen(onFinish = {
                            PrefsHelper.setOnboardingDone(this@MainActivity)
                            showOnboarding = false
                        })
                    } else if (showSettings) {
                        SettingsScreen(
                            appVersionName = packageManager.getPackageInfo(packageName, 0).versionName ?: "",
                            manualUpdateCheckState = viewModel.manualUpdateCheckState,
                            foundUpdateInfo = viewModel.updateInfo,
                            updateDownloadProgress = viewModel.updateDownloadProgress,
                            updateInstalling = viewModel.updateInstalling,
                            updateDownloadFailed = viewModel.updateDownloadFailed,
                            onCheckUpdate = { viewModel.checkForUpdateManually() },
                            onDownloadAndInstall = { viewModel.downloadAndInstallUpdate() },
                            onBack = { showSettings = false }
                        )
                    } else {
                        BoosterScreen(
                            onBass = { viewModel.setBass(it) },
                            onVirtualizer = { viewModel.setVirtualizer(it) },
                            onLoudness = { viewModel.setLoudness(it) },
                            onCompressor = { viewModel.setCompressor(it) },
                            onVocalFocus = { viewModel.setVocalFocus(it) },
                            onClarity = { viewModel.setClarity(it) },
                            onOutputGain = { viewModel.setOutputGain(it) }, // Batch 340
                            onEqualizerBand = { band, level -> viewModel.setEqualizerBand(band, level) },
                            onOpenHelp = { showOnboarding = true },
                            onOpenSettings = { showSettings = true },
                            bassSupported = viewModel.bassSupported,
                            virtualizerSupported = viewModel.virtualizerSupported,
                            loudnessSupported = viewModel.loudnessSupported,
                            compressorSupported = viewModel.compressorSupported,
                            bassStrengthSupported = viewModel.bassStrengthSupported,
                            virtualizerStrengthSupported = viewModel.virtualizerStrengthSupported,
                            // Batch 58: surfacing AudioEnhancerService.EffectState (Batch 57)
                            // ke BoosterScreen — di-poll berkala oleh viewModel sendiri
                            // (viewModelScope), bukan sekali baca kayak *Supported di atas.
                            bassEffectState = viewModel.bassEffectState,
                            virtualizerEffectState = viewModel.virtualizerEffectState,
                            loudnessEffectState = viewModel.loudnessEffectState,
                            compressorEffectState = viewModel.compressorEffectState,
                            compressorReach = viewModel.compressorReach, // Batch 276
                            equalizerEffectState = viewModel.equalizerEffectState,
                            // Batch 120 (Fase 8E, part 2/2): sama pola poll seperti 4 EffectState
                            // di atas, cuma sumbernya loop 50ms terpisah (lihat BoosterViewModel).
                            visualizerEffectState = viewModel.visualizerEffectState,
                            // Batch 158: provider — state 20x/detik dibaca di fase gambar SpectrumBars,
                            // bukan di sini (sebelumnya merekomposisi seluruh BoosterScreen tiap 50ms).
                            spectrumLevels = { viewModel.spectrumLevels },
                            onRecordAudioPermissionResult = { viewModel.onRecordAudioPermissionResult() },
                            onSpectrumVisible = { viewModel.setSpectrumVisible(it) }, // Batch 482
                            equalizerSupported = viewModel.equalizerSupported,
                            equalizerBandCount = viewModel.equalizerBandCount,
                            equalizerLevelMin = viewModel.equalizerLevelMin,
                            equalizerLevelMax = viewModel.equalizerLevelMax,
                            equalizerCenterFreqsHz = viewModel.equalizerCenterFreqsHz,
                            equalizerInitialLevels = viewModel.equalizerInitialLevels,
                            initialBass = PrefsHelper.getBass(this@MainActivity).toFloat(),
                            initialVirtualizer = PrefsHelper.getVirtualizer(this@MainActivity).toFloat(),
                            initialLoudness = PrefsHelper.getLoudness(this@MainActivity),
                            initialCompressorAmount = PrefsHelper.getCompressorAmount(this@MainActivity).toFloat(),
                            initialVocalFocus = PrefsHelper.getVocalFocus(this@MainActivity).toFloat(),
                            initialClarity = PrefsHelper.getClarity(this@MainActivity).toFloat(),
                            initialOutputGain = PrefsHelper.getOutputGain(this@MainActivity).toFloat(), // Batch 340
                            initialActivePreset = PrefsHelper.getActivePreset(this@MainActivity),
                            onActivePresetChange = { PrefsHelper.setActivePreset(this@MainActivity, it) },
                            notificationPermissionGranted = notificationPermissionGranted,
                            onOpenNotificationSettings = { openNotificationSettings() },
                            batteryUnrestricted = batteryUnrestricted,
                            backgroundRestricted = backgroundRestricted,
                            onRequestBatteryExemption = { requestIgnoreBatteryOptimizations() },
                            onOpenAppInfo = { openAppInfo() },
                            useDynamicColor = useDynamicColor,
                            onUseDynamicColorChange = {
                                useDynamicColor = it
                                PrefsHelper.setUseDynamicColor(this@MainActivity, it)
                            },
                            // Batch 38: BoosterScreen sekarang terima String key langsung
                            // (bukan Boolean themeStyleIsRadical, Batch 36) — mewadahi 3
                            // varian tema (Midnight Glass/Aurora Glass/Skeuomorphism)
                            // tanpa Boolean kedua yang gampang rancu.
                            appThemeStyleKey = appThemeStyleKey,
                            onThemeStyleChange = { newKey ->
                                appThemeStyleKey = newKey
                                PrefsHelper.setAppThemeStyle(this@MainActivity, newKey)
                            },
                            // Batch 421: pilihan manual fase warna Aurora Borealis (hub Tampilan -> Fase warna Aurora).
                            auroraPhaseMask = viewModel.auroraPhaseMask,
                            auroraPhase = viewModel.auroraPhase,
                            onAuroraPhaseToggle = { viewModel.toggleAuroraPhase(it) },
                            connectionState = viewModel.connectionState,
                            onRetryConnection = { viewModel.attemptBindService() },
                            onRestartService = { viewModel.startBoosterService() },
                            // Batch 62: tombol "Coba Ambil Alih Kontrol Lagi" (ControlRecoveryBanner).
                            onRetryControl = { viewModel.retryControlAcquisition() },
                            // Fase 0 item #9: state "Output-changed" (route audio pindah), beda
                            // dari EffectState (CONTROL_LOST/FAILED) — SkeuTintedCard biru info,
                            // bukan merah warning, lihat OutputRouteBanner (BoosterScreen.kt).
                            lastOutputRouteInfo = viewModel.lastOutputRouteInfo,
                            outputRouteInfoDismissed = viewModel.outputRouteInfoDismissed,
                            onDismissOutputRouteInfo = { viewModel.dismissOutputRouteInfo() },
                            requestedCustomPresetName = shortcutCustomPresetName,
                            onRequestedPresetConsumed = { shortcutCustomPresetName = null },
                            // Fitur baru: in-app update (UpdateManager.kt, BoosterViewModel).
                            updateInfo = viewModel.updateInfo,
                            updateDownloadProgress = viewModel.updateDownloadProgress,
                            updateInstalling = viewModel.updateInstalling,
                            hasDownloadedUpdate = viewModel.downloadedApkFile != null,
                            updateDownloadFailed = viewModel.updateDownloadFailed,
                            onDownloadUpdate = { viewModel.downloadAndInstallUpdate() },
                            onReinstallUpdate = { viewModel.reinstallDownloadedUpdate() },
                            onUpdateDownloadFailedShown = { viewModel.dismissUpdateDownloadFailed() }
                        )
                    }
                    }
                    }
                  }
                }
            }
        }
    }

    private fun openNotificationSettings() {
        try {
            // Batch 146: `ACTION_APP_NOTIFICATION_SETTINGS` + `EXTRA_APP_PACKAGE` baru ada di API 26
            // (minSdk 24). Di API 24-25 intent itu tidak dijamin menuju halaman app ini, jadi
            // fallback ke halaman detail app (toggle notifikasi tetap terjangkau dari sana).
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                }
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:$packageName")
                }
            }
            startActivity(intent)
        } catch (_: Exception) { }
    }

    private fun requestIgnoreBatteryOptimizations() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            try {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            } catch (e: Exception) {
                // Batch 205: dicatat (SpotBugs DE_MIGHT_IGNORE); perilaku tetap diam-diam bagi user.
                Log.w("MainActivity", "Gagal membuka dialog pengecualian optimasi baterai", e)
            }
        }
    }

    private fun openAppInfo() {
        try {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:$packageName")
                }
            )
        } catch (e: Exception) {
            Log.w("MainActivity", "Gagal membuka App Info", e)
        }
    }

    private fun refreshBatteryStatus() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        batteryUnrestricted = pm.isIgnoringBatteryOptimizations(packageName)
        backgroundRestricted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            getSystemService(ActivityManager::class.java)?.isBackgroundRestricted == true
        } else {
            false
        }
    }

    // Batch 162: beri tahu ViewModel kapan UI terlihat supaya loop polling-nya berhenti di background.
    private var frameListener: android.view.Window.OnFrameMetricsAvailableListener? = null // Batch 331

    override fun dispatchTouchEvent(ev: android.view.MotionEvent?): Boolean {
        FrameStats.noteTouch() // Batch 332: penanda "sedang disentuh/scroll" untuk ringkasan frame (satu angka, tanpa alokasi)
        return super.dispatchTouchEvent(ev)
    }

    /** Batch 420: Reduced Motion (spesifikasi Aurora bagian 1 poin 4): animasi sistem dimatikan atau mode hemat baterai = fase warna terkunci di Fase 0. */
    private fun auroraPhaseLocked(): Boolean {
        val animatorScale = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        val powerSave = getSystemService(PowerManager::class.java)?.isPowerSaveMode == true
        return BorealPhaseCycle.isLocked(animatorScale, powerSave)
    }

    override fun onStart() {
        super.onStart()
        viewModel.setUiActive(true)
        viewModel.onUiStarted(auroraPhaseLocked()) // Batch 420: siklus warna Aurora Borealis maju satu fase (event-driven, tanpa timer)
        Log.i("MainActivity", "LIFECYCLE ui aktif=true") // Batch 242: bukti kapan spektrum boleh dijeda (log kedua tak memuat ini)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) frameListener = FrameStats.attach(window) // Batch 331
    }

    override fun onStop() {
        super.onStop()
        viewModel.setUiActive(false)
        viewModel.onUiStopped(isChangingConfigurations) // Batch 420: rotasi layar bukan "UI terlihat lagi"
        Log.i("MainActivity", "LIFECYCLE ui aktif=false") // Batch 242
        FrameStats.detach(window, frameListener) // Batch 331
        frameListener = null
        // Batch 481: cache bitmap global (batas 32 MB + 40 MB) tak boleh ikut tertahan selama service hidup tanpa UI.
        if (!isChangingConfigurations) {
            clearDepthBitmapCache()
            clearReliefBitmapCache()
        }
    }

    override fun onResume() {
        super.onResume()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }
        // Batch 126 (laporan user: nunggu 15 menit watchdog kelamaan buat widget/QS
        // Tile sinkron balik) — buka app juga titik yang sering & murah buat resync
        // paksa keduanya ke `isRunning` ground truth SEKARANG, gak usah nunggu tick
        // watchdog berikutnya kalau user kebetulan buka app duluan.
        BoosterWidgetProvider.refreshAll(this)
        QuickToggleTileService.requestTileUpdate(this)
        refreshBatteryStatus()
        // Batch 171 (port LagFix v133): task baru (dibuka dari notifikasi/tile/widget/shortcut) tidak
        // mewarisi flag excludeFromRecents task lama -> terapkan ulang sesuai status service sekarang.
        AudioEnhancerService.syncExcludeFromRecents(this)
    }
}

/** Batch 379: latar tema berkedalaman non-Space (gradien layar + butiran) = SATU layer luring di Box saudara di belakang konten. GPU merender layer
 *  itu sekali, lalu tiap frame scroll hanya menempelkan satu tekstur opak (bukan gradien layar penuh + butiran ber-alpha layar penuh tiap frame).
 *  Layer tak berisi konten layar, jadi scroll/geser slider tidak merendernya ulang. Tampilan identik; tanpa animasi. NOT VERIFIED di device (fps). */
@androidx.compose.runtime.Composable
private fun FlatBackdropLayer(screenBrush: Brush, grainAlpha: Float) {
    // Batch 488: Aurora Glass punya latar sendiri (jendela kipas + tirai aurora), tetap satu layer luring.
    // Batch 495: tema bawaan = Obsidian Tide.
    if (screenBrush === ScreenBackgroundBrush) {
        ObsidianTideBackdropLayer()
        return
    }
    // Batch 492: Serene M3 = taman zen.
    if (screenBrush === SereneScreenBackgroundBrush) {
        SereneGardenBackdropLayer(screenBrush, grainAlpha)
        return
    }
    // Batch 491: Old Money = ruang klub.
    if (screenBrush === OldMoneyScreenBackgroundBrush) {
        OldMoneyClubBackdropLayer(screenBrush, grainAlpha)
        return
    }
    // Batch 526: Hi-Fi 78 = aluminium sikat + walnut.
    if (screenBrush === StudioEqScreenBackgroundBrush) {
        StudioRackBackdropLayer(screenBrush, grainAlpha)
        return
    }
    // Batch 489: Neumorphism = hutan pinus berkabut.
    if (screenBrush === NeumoScreenBackgroundBrush) {
        NeumoGroveBackdropLayer()
        return
    }
    if (screenBrush === AuroraScreenBackgroundBrush) {
        AuroraGlassBackdropLayer()
        return
    }
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .background(screenBrush)
            .then(if (grainAlpha > 0f) Modifier.skeuBackdropGrain(grainAlpha) else Modifier)
    )
}
