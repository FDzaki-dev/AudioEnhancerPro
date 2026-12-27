package com.audioenhancer.booster

// Batch 73: layar baru, entry point cek-update MANUAL — user tegur eksplisit gak ada
// cara mantau/trigger update selain nunggu banner otomatis (UpdateBanner,
// BoosterScreen.kt) yang cuma nongol KALAU ada rilis baru & disembunyikan total kalau
// enggak (checkForUpdate() jalan diam-diam, gagalnya pun ditelan — lihat UpdateManager.kt).
// Batch 81 (REVISI Batch 73 — user keluhkan hasil "ketemu update" gak informatif +
// maksa bolak-balik tab ke layar utama cuma buat unduh): section ini SEKARANG juga
// nampilkan ringkasan 1-baris rilis + tombol unduh LANGSUNG di sini begitu ketemu
// update — BUKAN lagi cuma "lihat banner di layar utama". Tetap 0 logic unduh
// baru/duplikat: reuse penuh state (`updateDownloadProgress` dkk) & fungsi
// (`downloadAndInstallUpdate()`) yang sudah ada di ViewModel, yang SAMA dipakai
// UpdateBanner — UpdateBanner tetap muncul juga kalau user balik ke layar utama
// (state `updateInfo` dibagi bareng), cuma sekarang bukan satu-satunya jalan lagi.

import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.layout.Box
import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    appVersionName: String,
    manualUpdateCheckState: BoosterViewModel.ManualUpdateCheckState,
    foundUpdateInfo: UpdateManager.UpdateInfo?,
    updateDownloadProgress: Float?,
    updateInstalling: Boolean,
    updateDownloadFailed: Boolean,
    onCheckUpdate: () -> Unit,
    onDownloadAndInstall: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = rememberAppHaptics()
    // Batch 97: dibaca+ditulis LANGSUNG di sini (pola sama seperti `customPresets` di
    // BoosterScreen.kt) — SENGAJA TIDAK di-hoist ke MainActivity.kt (0 param/callback baru
    // di SettingsScreen/BoosterScreen buat ini). Aman karena MainActivity.kt me-render
    // BoosterScreen/SettingsScreen lewat percabangan if/else-if/else yang SALING EKSKLUSIF
    // (lihat showSettings) — pindah balik ke BoosterScreen selalu berarti composable itu
    // masuk ulang dari awal (state lama dibuang), jadi `remember` di BoosterScreen otomatis
    // baca nilai TERBARU dari PrefsHelper begitu user tekan tombol kembali di sini, tanpa
    // butuh state di-hoist sama sekali.
    var useHorizontalLayout by remember { mutableStateOf(PrefsHelper.getUseHorizontalTabLayout(context)) }

    // Batch 358 (kebijakan anti-scrolling, tahap 1): layar dibagi 4 tab (Aplikasi/Waktu/Audio/Data) — judul + bilah tab TETAP,
    // hanya isi tab yang ditampilkan (1-3 kartu, bukan 9 kartu dalam 1 scroll panjang). Scroll vertikal di isi tab tinggal jaring
    // pengaman bila konten tak muat (layar kecil / fontScale besar), bukan lagi cara utama menjangkau menu. Padding horizontal
    // ada DI DALAM area scroll supaya bayangan kartu tak terclip (alasan sama Batch 220). Tanpa HorizontalPager (B104-B105).
    // Batch 407 (pulihkan tab terakhir): peluncuran dingin membuka tab Pengaturan yang terakhir dipakai; rotasi/pemulihan proses tetap lewat `rememberSaveable`.
    var settingsTab by rememberSaveable { mutableIntStateOf(PrefsHelper.getLastSettingsTab(context, SETTINGS_TAB_LAST_INDEX)) }
    LaunchedEffect(settingsTab) {
        val tab = settingsTab
        withContext(Dispatchers.IO) { PrefsHelper.setLastSettingsTab(context, tab) }
    }
    val tabLabelApp = stringResource(R.string.settings_app_section_title)
    val tabLabelTime = stringResource(R.string.settings_tab_time)
    val tabLabelAudio = stringResource(R.string.settings_tab_audio)
    val tabLabelData = stringResource(R.string.settings_tab_data)
    val settingsTabLabels = remember(tabLabelApp, tabLabelTime, tabLabelAudio, tabLabelData) {
        listOf(tabLabelApp, tabLabelTime, tabLabelAudio, tabLabelData)
    }
    // Batch 404: tab Data = 3 ubin (Cadangkan Preset / Log Debug / Statistik); isi tiap kartu = halaman sendiri (`dataPage`, tahan rotasi).
    // Kembali (sistem atau panah judul) menutup halaman dulu, baru keluar dari Pengaturan; pindah tab mereset halaman.
    var dataPage by rememberSaveable { mutableIntStateOf(DATA_PAGE_HUB) }
    BackHandler(enabled = settingsTab == SETTINGS_TAB_LAST_INDEX && dataPage != DATA_PAGE_HUB) { dataPage = DATA_PAGE_HUB }
    val tabScroll = rememberScrollState()
    LaunchedEffect(settingsTab, dataPage) {
        if (settingsTab != SETTINGS_TAB_LAST_INDEX) dataPage = DATA_PAGE_HUB
        tabScroll.scrollTo(0)
    }
    // Batch 359: geser horizontal di isi tab = pindah tab (kiri = berikutnya, kanan = sebelumnya), tanpa pager/animasi.
    // `rememberUpdatedState` supaya detektor (key Unit, tak dibuat ulang) selalu membaca tab terkini.
    val currentSettingsTab by rememberUpdatedState(settingsTab)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 22.dp, top = 22.dp, end = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkeuIconButton(onClick = {
                if (settingsTab == SETTINGS_TAB_LAST_INDEX && dataPage != DATA_PAGE_HUB) dataPage = DATA_PAGE_HUB else onBack()
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Spacer(modifier = Modifier.width(4.dp))
            // Batch 90: SEBELUMNYA pakai headlineMedium (sama token dengan judul
            // "Boomly" di BoosterScreen.kt) — sejak token itu dinaikkan ke skala
            // iOS Large Title asli (34sp, roadmap.md Fase 7 Fase 2 opsi B), title
            // di sini jadi kegedean buat muat 1 baris di sebelah tombol back.
            // Pola iOS asli: layar yang di-push (bukan root) pakai title INLINE
            // kecil di navigation bar (17pt Semibold), Large Title cuma dipakai
            // root screen — persis kasus di sini (SettingsScreen dibuka dari
            // ikon ⚙️ BoosterScreen, bukan root). `titleMedium` (17sp SemiBold,
            // SUDAH ADA, tidak berubah) pas persis buat pola ini, 0 token baru.
            Text(
                stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            // Batch 417 (Aurora Borealis Fase 4, lencana sudut): sisa lebar baris judul, rata kanan; hanya tema HUD, lain = tanpa gambar/tata letak.
            AuroraGlyphBadge(Modifier.weight(1f).padding(start = 8.dp))
        }

        // Batch 394 (Aurora Borealis Fase 4): garis kompas glyph di bawah judul; hanya tema HUD, lain = tanpa gambar/tata letak.
        AuroraGlyphCompass(Modifier.padding(start = 22.dp, top = 10.dp, end = 22.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Column(modifier = Modifier.padding(horizontal = 22.dp)) {
            SkeuTabBar(
                labels = remember(settingsTabLabels) { SkeuTabLabels(settingsTabLabels) },
                selectedIndex = settingsTab,
                onSelect = { settingsTab = it }
            ) {
                TabRow(
                    selectedTabIndex = settingsTab,
                    containerColor = Color.Transparent,
                    divider = {}
                ) {
                    settingsTabLabels.forEachIndexed { index, label ->
                        Tab(
                            selected = settingsTab == index,
                            onClick = { settingsTab = index },
                            selectedContentColor = MaterialTheme.colorScheme.primary,
                            unselectedContentColor = LocalSkeuTokens.current.mutedText,
                            text = {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (settingsTab == index) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    var totalDragPx = 0f
                    val thresholdPx = SETTINGS_TAB_SWIPE_THRESHOLD_DP.dp.toPx()
                    detectHorizontalDragGestures(
                        onDragStart = { totalDragPx = 0f },
                        onDragEnd = {
                            val target = (currentSettingsTab + settingsSwipeDelta(totalDragPx, thresholdPx))
                                .coerceIn(0, SETTINGS_TAB_LAST_INDEX)
                            totalDragPx = 0f
                            if (target != currentSettingsTab) settingsTab = target
                        },
                        onDragCancel = { totalDragPx = 0f },
                        onHorizontalDrag = { _, dragAmount -> totalDragPx += dragAmount }
                    )
                }
                // Batch 404: gulir hanya hidup bila isi tab melebihi layar (jaring pengaman); selama muat = tanpa gulir & tanpa efek regang.
                .verticalScroll(tabScroll, enabled = tabScroll.maxValue > 0)
                .padding(start = 22.dp, end = 22.dp, bottom = 22.dp)
        ) {
        Spacer(modifier = Modifier.height(16.dp))
        if (settingsTab == 0) {

        // Batch 288: label seksi tak lagi sama dgn judul layar ("Pengaturan" dua kali berurutan).
        SectionLabel(text = stringResource(R.string.settings_app_section_title))
        // Batch 425: saklar sembunyi dari Recents; diterapkan langsung ke task yang sedang terbuka.
        var hideFromRecents by remember { mutableStateOf(PrefsHelper.getHideFromRecents(context)) }
        SkeuCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = hideFromRecents,
                        onValueChange = {
                            hideFromRecents = it
                            PrefsHelper.setHideFromRecents(context, it)
                            AudioEnhancerService.syncExcludeFromRecents(context)
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        role = Role.Switch
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsSwitchText(R.string.settings_hide_recents_title, R.string.settings_hide_recents_desc, checked = hideFromRecents)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        // Batch 438: tampil/sembunyi kartu Spectrum Visualizer di layar utama.
        var showSpectrum by remember { mutableStateOf(PrefsHelper.getShowSpectrum(context)) }
        SkeuCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = showSpectrum,
                        onValueChange = {
                            showSpectrum = it
                            PrefsHelper.setShowSpectrum(context, it)
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        role = Role.Switch
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.spectrum_title),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                SkeuSwitch(checked = showSpectrum, onCheckedChange = null)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        // Batch 91 (roadmap.md Fase 7 Fase 2 opsi A, "Grouped-list SettingsScreen.kt"):
        // diaudit dulu sebelum ubah apa pun (bukan langsung refactor) — screen ini
        // SEBELUMNYA render versi-app sebagai 1 baris teks gabung ("Versi aplikasi: X")
        // lalu tombol full-width nempel persis di bawahnya TANPA pemisah visual antara
        // "info" dan "aksi" — beda dari pola iOS Settings asli (Settings > General >
        // About: baris "Version" [label kiri, value kanan] TERPISAH dari baris aksi di
        // bawahnya lewat garis tipis grouped-list). Konten LAIN di card ini (tombol cek
        // update + status/notes/download conditional Batch 73/81) TIDAK direstruktur —
        // itu 1 alur aksi tunggal, bukan beberapa baris sejajar kayak Bass/Virtualizer/
        // Loudness, jadi TIDAK butuh dipecah lagi jadi row-row terpisah (ZERO-REFACTOR
        // bagian yang gak relevan ke task).
        SkeuCard {
            Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                // Baris versi: label kiri + value kanan, pola row iOS asli ("Version  17.2"),
                // BUKAN 1 baris gabung "Versi aplikasi: 17.2" lagi. String lama
                // `settings_app_version_label` (format gabungan) sudah tidak dipakai di sini,
                // ganti `settings_app_version_row_label` (label polos, 0 placeholder).
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.settings_app_version_row_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        appVersionName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LocalSkeuTokens.current.mutedText
                    )
                }

                // Batch 92 (fix validasi screenshot 349772.jpg): `SkeuGroupDivider()`
                // default `startIndent=50.dp` DIRANCANG buat skip lebar icon-box 40dp +
                // spacing Row 10dp di `FeatureControl` (biar divider align ke bawah TEKS
                // judul, bukan ke bawah icon — lihat komentar `SkeuGroupDivider` di
                // `SkeuomorphicComponents.kt`). Baris "Versi Aplikasi" di sini TIDAK
                // punya icon sama sekali, jadi 50dp default itu jadi indent NYASAR yang
                // gak align ke elemen apa pun di atasnya (screenshot user nunjukin garis
                // mulai jauh di kanan dari teks "Versi Aplikasi", padahal harusnya flush).
                // `startIndent=0.dp` biar align rata sama teks di atasnya, bukan ngikut
                // asumsi icon-box yang gak ada di baris ini.
                SkeuGroupDivider(startIndent = 0.dp)

                val isChecking = manualUpdateCheckState == BoosterViewModel.ManualUpdateCheckState.CHECKING
                // B501: tombol isian aksen di dalam soket cekung supaya elevasinya terbaca di atas kartu.
                val socket = if (LocalSkeuTokens.current.depth != null) {
                    Modifier
                        .reliefRecessed(LocalReliefTokens.current, RoundedCornerShape(22.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                } else {
                    Modifier
                }
                Box(modifier = Modifier.fillMaxWidth().then(socket)) {
                    SkeuButton(
                        onClick = onCheckUpdate,
                        enabled = !isChecking,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isChecking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = LocalContentColor.current,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Filled.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_check_update_button))
                    }
                }

                val statusText = when (manualUpdateCheckState) {
                    BoosterViewModel.ManualUpdateCheckState.CHECKING ->
                        stringResource(R.string.settings_checking_update)
                    BoosterViewModel.ManualUpdateCheckState.UP_TO_DATE ->
                        stringResource(R.string.settings_up_to_date)
                    BoosterViewModel.ManualUpdateCheckState.FOUND ->
                        stringResource(R.string.settings_update_found, appVersionName, foundUpdateInfo?.versionName ?: "")
                    BoosterViewModel.ManualUpdateCheckState.ERROR ->
                        stringResource(R.string.settings_check_update_failed)
                    BoosterViewModel.ManualUpdateCheckState.IDLE -> null
                }
                if (statusText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val statusColor = when (manualUpdateCheckState) {
                        BoosterViewModel.ManualUpdateCheckState.ERROR -> MaterialTheme.colorScheme.error
                        BoosterViewModel.ManualUpdateCheckState.FOUND,
                        BoosterViewModel.ManualUpdateCheckState.UP_TO_DATE -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    // Batch 299: status FOUND memuat penanda panah (`UpdateManager.ARROW_MARKER`) yang digambar sebagai
                    // ikon vektor — glyph panah Unicode dirender rusak oleh font sistem sebagian HP.
                    if (manualUpdateCheckState == BoosterViewModel.ManualUpdateCheckState.FOUND) {
                        VersionArrowText(statusText, statusColor)
                    } else {
                        Text(statusText, style = MaterialTheme.typography.bodySmall, color = statusColor)
                    }
                }

                // Batch 81 (diminta user — feedback "ketemu update" sebelumnya cuma
                // nyuruh pindah ke layar utama buat lihat detail/unduh, dikeluhkan
                // bolak-balik tab & gak informatif): tampilkan ringkasan 1-baris
                // (UpdateManager.extractReleaseSummary, BUKAN link changelog
                // selengkapnya) + tombol unduh LANGSUNG di sini. Reuse state/fungsi
                // unduh yang SUDAH ADA di ViewModel (dipakai bareng UpdateBanner di
                // BoosterScreen) — 0 logic unduh baru/duplikat, cuma wiring.
                if (manualUpdateCheckState == BoosterViewModel.ManualUpdateCheckState.FOUND &&
                    foundUpdateInfo != null
                ) {
                    if (foundUpdateInfo.releaseNotes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            stringResource(R.string.settings_whats_new_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            foundUpdateInfo.releaseNotes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val isDownloading = updateDownloadProgress != null
                    SkeuOutlinedButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress) // Batch 413: umpan balik instan
                            onDownloadAndInstall()
                        },
                        enabled = !isDownloading && !updateInstalling,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (updateInstalling) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.update_installing_button))
                        } else if (isDownloading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                stringResource(
                                    R.string.update_downloading_label,
                                    ((updateDownloadProgress ?: 0f) * 100).toInt()
                                )
                            )
                        } else {
                            Icon(Icons.Filled.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.update_download_button))
                        }
                    }
                    if (updateDownloadFailed) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            stringResource(R.string.update_download_failed_message),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        // Batch 97: request eksplisit user — revert layar utama dari tab horizontal
        // (Batch 94-96) balik ke 1 scroll vertikal SEBAGAI DEFAULT, mode tab horizontal
        // TETAP ADA tapi dipindah jadi opsi custom opt-in di sini (BUKAN dihapus — 0
        // logic BoosterScreen.kt dibuang, cuma di-gate di balik toggle ini).
        Spacer(modifier = Modifier.height(20.dp))
        SectionLabel(text = stringResource(R.string.settings_layout_section_title))
        SkeuCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = useHorizontalLayout,
                        onValueChange = {
                            useHorizontalLayout = it
                            PrefsHelper.setUseHorizontalTabLayout(context, it)
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        role = Role.Switch
                    )
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsSwitchText(R.string.settings_horizontal_layout_title, R.string.settings_horizontal_layout_desc, checked = useHorizontalLayout)
            }
        }
        }

        // Batch 132 (instruksi eksplisit user, alasan baterai): kartu "Pemulihan Cepat"
        // (izin Alarm & pengingat, Batch 128) DIHAPUS — heartbeat exact-alarm di
        // baliknya sudah dimatikan permanen (`ServiceWatchdogWorker.scheduleExactRecovery()`
        // sekarang no-op). Mempertahankan kartu ini akan menampilkan status/tombol izin
        // yang TIDAK LAGI berpengaruh ke behavior apa pun — UI bohong, lebih baik dihapus
        // daripada dibiarkan. String `settings_fast_recovery_*` di strings.xml sudah
        // dihapus (Batch 145, ID+EN). Pemulihan otomatis sekarang: watchdog 15
        // menit saja (`ServiceWatchdogWorker`, tidak berubah).
        // Batch 119 (Fase 8 roadmap item B, "Sleep timer" bagian 1 — instruksi user "next"):
        // auto-stop Boomly setelah N menit. Sumber kebenaran = `PrefsHelper` (waktu berakhir
        // absolut) yang dibaca Service; UI cuma menulis lewat `AudioEnhancerService.
        // requestSleepTimer()/cancelSleepTimer()` & polling 1 dtk buat tampilan sisa waktu
        // (state LOKAL, 0 hoist ke ViewModel — pola sama seperti `backupStatus` di bawah).
        if (settingsTab == 1) {
        SectionLabel(text = stringResource(R.string.settings_sleep_timer_section_title))
        var sleepEndAt by remember { mutableLongStateOf(PrefsHelper.getSleepTimerEndAt(context)) }
        var sleepNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
        var sleepServiceRunning by remember { mutableStateOf(AudioEnhancerService.isRunning) }
        val lifecycleOwner = context as? LifecycleOwner
        LaunchedEffect(lifecycleOwner) {
            lifecycleOwner?.lifecycle?.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    sleepEndAt = PrefsHelper.getSleepTimerEndAt(context)
                    sleepServiceRunning = AudioEnhancerService.isRunning
                    // Batch 375 (audit anti-jank): `sleepNow` dibaca di komposisi (`sleepRemainingMs`), jadi menulisnya tiap detik
                    // merekomposisi layar walau Timer Tidur mati. Kini ditulis hanya selagi timer berjalan (`sleepEndAt > now`) atau
                    // sekali lagi saat habis (`sleepNow < sleepEndAt`, agar kartu berganti ke mode pilih durasi). Penulisan nilai
                    // sama tidak merekomposisi, jadi `sleepEndAt`/`sleepServiceRunning` tetap aman dibaca tiap detik.
                    val now = System.currentTimeMillis()
                    if (sleepEndAt > now || sleepNow < sleepEndAt) sleepNow = now
                    delay(1000L)
                }
            }
        }
        val sleepRemainingMs = sleepEndAt - sleepNow
        val sleepTimerActive = sleepServiceRunning && sleepRemainingMs > 0L
        SkeuCard {
            Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                Text(
                    stringResource(R.string.settings_sleep_timer_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalSkeuTokens.current.mutedText
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (sleepTimerActive) {
                    Text(
                        stringResource(R.string.settings_sleep_timer_active, formatSleepRemaining(sleepRemainingMs)),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SkeuOutlinedButton(
                        onClick = {
                            AudioEnhancerService.cancelSleepTimer(context)
                            sleepEndAt = 0L
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.settings_sleep_timer_cancel))
                    }
                } else {
                    val onPickSleep: (Int) -> Unit = { minutes ->
                        AudioEnhancerService.requestSleepTimer(context, minutes)
                        sleepNow = System.currentTimeMillis()
                        sleepEndAt = PrefsHelper.getSleepTimerEndAt(context)
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    SleepTimerDurationRow(SLEEP_MINUTES_SHORT, sleepServiceRunning, onPickSleep)
                    Spacer(modifier = Modifier.height(8.dp))
                    SleepTimerDurationRow(SLEEP_MINUTES_LONG, sleepServiceRunning, onPickSleep)
                    if (!sleepServiceRunning) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.settings_sleep_timer_need_running),
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalSkeuTokens.current.mutedText
                        )
                    }
                }
            }
        }

        // Batch 134 (Fase 8 B, ROI #7 "Scheduler", instruksi user "kerjakan Scheduler dulu"
        // — fade-out Timer Tidur DILEWATI atas pilihan user): jadwal harian nyala/mati.
        // UI cuma baca/tulis `PrefsHelper` lalu panggil `ScheduleWorker.reschedule()` (pola
        // sama Auto-profile di bawah: state lokal, 0 hoist ke ViewModel/MainActivity).
        // Jam nyala == jam mati DITOLAK (event bertabrakan), bukan diam-diam diubah.
        Spacer(modifier = Modifier.height(20.dp))
        SectionLabel(text = stringResource(R.string.settings_schedule_section_title))
        var scheduleEnabled by remember { mutableStateOf(PrefsHelper.getScheduleEnabled(context)) }
        var scheduleStartMin by remember { mutableIntStateOf(PrefsHelper.getScheduleStartMinutes(context)) }
        var scheduleStopMin by remember { mutableIntStateOf(PrefsHelper.getScheduleStopMinutes(context)) }
        // Batch 239: rememberSaveable — state sementara ini hilang saat rotasi (Activity di-recreate) bila hanya `remember`.
        var scheduleTimeConflict by rememberSaveable { mutableStateOf(false) }
        // Batch 207: hari aktif jadwal (bitmask, default semua hari); minimal 1 hari tetap aktif.
        var scheduleDays by remember { mutableIntStateOf(PrefsHelper.getScheduleDays(context)) }
        var scheduleDaysMinOne by rememberSaveable { mutableStateOf(false) }
        // Batch 151: preset per jadwal — snapshot nama preset sekali (pola SAMA `autoProfilePresetNames` di bawah).
        val schedulePresetNames = remember { PrefsHelper.getCustomPresets(context).map { it.name } }
        var schedulePreset by remember { mutableStateOf(PrefsHelper.getSchedulePreset(context)) }
        SkeuCard {
            Column(modifier = Modifier.animateContentSize().padding(16.dp).fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = scheduleEnabled,
                            onValueChange = {
                                scheduleEnabled = it
                                PrefsHelper.setScheduleEnabled(context, it)
                                ScheduleWorker.reschedule(context)
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            role = Role.Switch
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsSwitchText(R.string.settings_schedule_title, R.string.settings_schedule_desc, checked = scheduleEnabled)
                }
                if (scheduleEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ScheduleTimeRow(stringResource(R.string.settings_schedule_start_label), scheduleStartMin) { picked ->
                        if (picked == scheduleStopMin) {
                            scheduleTimeConflict = true
                        } else {
                            scheduleTimeConflict = false
                            scheduleStartMin = picked
                            PrefsHelper.setScheduleStartMinutes(context, picked)
                            ScheduleWorker.reschedule(context)
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    ScheduleTimeRow(stringResource(R.string.settings_schedule_stop_label), scheduleStopMin) { picked ->
                        if (picked == scheduleStartMin) {
                            scheduleTimeConflict = true
                        } else {
                            scheduleTimeConflict = false
                            scheduleStopMin = picked
                            PrefsHelper.setScheduleStopMinutes(context, picked)
                            ScheduleWorker.reschedule(context)
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    ScheduleDaysRow(stringResource(R.string.settings_schedule_days_label), scheduleDays) { bit ->
                        val next = scheduleDays xor (1 shl bit)
                        if (next == 0) {
                            scheduleDaysMinOne = true
                        } else {
                            scheduleDaysMinOne = false
                            scheduleDays = next
                            PrefsHelper.setScheduleDays(context, next)
                            ScheduleWorker.reschedule(context)
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }
                    if (schedulePresetNames.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        AutoProfileRouteRow(
                            stringResource(R.string.settings_schedule_preset_label),
                            schedulePresetNames, schedulePreset
                        ) { picked ->
                            schedulePreset = picked
                            PrefsHelper.setSchedulePreset(context, picked)
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    } else {
                        // Batch 285 (Fase 3, empty state): dulu baris pilih preset HILANG tanpa penjelasan bila belum ada
                        // preset custom (beda dari Profil Otomatis di bawah yang sudah punya petunjuk).
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            stringResource(R.string.settings_schedule_need_preset),
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalSkeuTokens.current.mutedText
                        )
                    }
                    if (scheduleTimeConflict) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.settings_schedule_same_time),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (scheduleDaysMinOne) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.settings_schedule_days_min_one),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.settings_schedule_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalSkeuTokens.current.mutedText
                    )
                }
            }
        }
        }

        // Batch 122 (Fase 8 roadmap item B, ROI #5 "Auto-profile per output device" —
        // instruksi user "next"): extend `OutputRouteBanner`/`onOutputRouteChanged()`
        // (Service, Batch 82/83, SUDAH ADA) dari sekadar info banner jadi BENERAN
        // auto-apply preset custom. Opt-in (default MATI, lihat PrefsHelper.
        // getAutoProfileEnabled) — mengubah efek TANPA sentuhan user butuh persetujuan
        // eksplisit. Sumber kebenaran = `PrefsHelper` per kategori (`ROUTE_CATEGORY_*`
        // di AudioEnhancerService), dibaca Service saat route berubah; UI di sini CUMA
        // baca/tulis prefs langsung (pola SAMA `useHorizontalLayout` di atas, 0 hoist ke
        // ViewModel/MainActivity). Preset BUILT-IN (4 preset bawaan) TIDAK didukung —
        // definisinya cuma ada di `BoosterScreen.kt` (private, UI-only), SENGAJA di luar
        // scope biar tidak perlu refactor pindahin preset table ke layer Service
        // (Tunnel Vision).
        // Batch 336: saklar "Hemat baterai saat netral" (opt-in, default MATI). Hanya menulis prefs (pola SAMA `autoProfileEnabled`); service
        // memantau perubahannya sendiri, jadi 0 callback baru ke ViewModel/MainActivity.
        if (settingsTab == 2) {
        SectionLabel(text = stringResource(R.string.settings_idle_bypass_section_title))
        var idleBypassEnabled by remember { mutableStateOf(PrefsHelper.getIdleBypass(context)) }
        SkeuCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = idleBypassEnabled,
                        onValueChange = {
                            idleBypassEnabled = it
                            PrefsHelper.setIdleBypass(context, it)
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        role = Role.Switch
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsSwitchText(R.string.settings_idle_bypass_title, R.string.settings_idle_bypass_desc, checked = idleBypassEnabled)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        SectionLabel(text = stringResource(R.string.settings_auto_profile_section_title))
        var autoProfileEnabled by remember { mutableStateOf(PrefsHelper.getAutoProfileEnabled(context)) }
        // Snapshot sekali (pola sama `customPresets` di BoosterScreen.kt tapi TANPA
        // remember-state reaktif — user yang mau assign preset yang BARU dibuat cukup
        // balik ke layar utama simpan preset, lalu ke sini lagi, re-entry re-read prefs
        // otomatis, SAMA seperti `useHorizontalLayout`).
        val autoProfilePresetNames = remember { PrefsHelper.getCustomPresets(context).map { it.name } }
        var autoProfileSpeaker by remember { mutableStateOf(PrefsHelper.getAutoProfileForRoute(context, AudioEnhancerService.ROUTE_CATEGORY_SPEAKER)) }
        var autoProfileWired by remember { mutableStateOf(PrefsHelper.getAutoProfileForRoute(context, AudioEnhancerService.ROUTE_CATEGORY_WIRED)) }
        var autoProfileBluetooth by remember { mutableStateOf(PrefsHelper.getAutoProfileForRoute(context, AudioEnhancerService.ROUTE_CATEGORY_BLUETOOTH)) }
        var autoProfileUsb by remember { mutableStateOf(PrefsHelper.getAutoProfileForRoute(context, AudioEnhancerService.ROUTE_CATEGORY_USB)) }
        SkeuCard {
            Column(modifier = Modifier.animateContentSize().padding(16.dp).fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = autoProfileEnabled,
                            onValueChange = {
                                autoProfileEnabled = it
                                PrefsHelper.setAutoProfileEnabled(context, it)
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            role = Role.Switch
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsSwitchText(R.string.settings_auto_profile_title, R.string.settings_auto_profile_desc, checked = autoProfileEnabled)
                }
                if (autoProfileEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    if (autoProfilePresetNames.isEmpty()) {
                        Text(
                            stringResource(R.string.settings_auto_profile_need_preset),
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalSkeuTokens.current.mutedText
                        )
                    } else {
                        AutoProfileRouteRow(
                            stringResource(R.string.settings_auto_profile_route_speaker),
                            autoProfilePresetNames, autoProfileSpeaker
                        ) { picked ->
                            autoProfileSpeaker = picked
                            PrefsHelper.setAutoProfileForRoute(context, AudioEnhancerService.ROUTE_CATEGORY_SPEAKER, picked)
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        AutoProfileRouteRow(
                            stringResource(R.string.settings_auto_profile_route_wired),
                            autoProfilePresetNames, autoProfileWired
                        ) { picked ->
                            autoProfileWired = picked
                            PrefsHelper.setAutoProfileForRoute(context, AudioEnhancerService.ROUTE_CATEGORY_WIRED, picked)
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        AutoProfileRouteRow(
                            stringResource(R.string.settings_auto_profile_route_bluetooth),
                            autoProfilePresetNames, autoProfileBluetooth
                        ) { picked ->
                            autoProfileBluetooth = picked
                            PrefsHelper.setAutoProfileForRoute(context, AudioEnhancerService.ROUTE_CATEGORY_BLUETOOTH, picked)
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        AutoProfileRouteRow(
                            stringResource(R.string.settings_auto_profile_route_usb),
                            autoProfilePresetNames, autoProfileUsb
                        ) { picked ->
                            autoProfileUsb = picked
                            PrefsHelper.setAutoProfileForRoute(context, AudioEnhancerService.ROUTE_CATEGORY_USB, picked)
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }
                }
            }
        }
        }

        // Batch 114 (Fase 8 roadmap item D — Export/Import preset, request eksplisit
        // user "planning biar lebih powerful"): backup/restore preset custom ke file
        // .json lewat Storage Access Framework. State status LOKAL di composable ini
        // (pola sama seperti `useHorizontalLayout` di atas — 0 hoist ke MainActivity/
        // BoosterViewModel; screen ini re-entry dari awal tiap dibuka lewat percabangan
        // if/else-if eksklusif MainActivity.kt, lihat komentar Batch 97 di atas). String
        // template dibaca via stringResource() DI SINI (composable scope) lalu diformat
        // manual (`String.format`) di dalam callback launcher — stringResource(id, args)
        // TIDAK BISA dipanggil di luar composition (di dalam launcher/coroutine callback).
        // Batch 152: pesan SUKSES export/import kini `plurals` (lint PluralsCandidate; "1 presets"
        // salah di EN) lewat `context.resources.getQuantityString` DI callback (non-composable).
        // Guard Thread Safety: baca/tulis FILE (ContentResolver stream) WAJIB
        // Dispatchers.IO, BUKAN blocking Main thread — beda dari baca SharedPreferences
        // polos (`getCustomPresets`, dipakai sinkron di banyak tempat lain di codebase
        // ini termasuk cek isEmpty() di bawah, data kecil, bukan "I/O berat").
        if (settingsTab == SETTINGS_TAB_LAST_INDEX) {
        val exportEmptyMsg = stringResource(R.string.settings_export_preset_empty)
        val exportFailedMsg = stringResource(R.string.settings_export_preset_failed)
        val importFailedMsg = stringResource(R.string.settings_import_preset_failed)
        val scope = rememberCoroutineScope()
        var backupStatus by rememberSaveable { mutableStateOf<String?>(null) }
        var backupStatusIsError by rememberSaveable { mutableStateOf(false) }

        val exportLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/json")
        ) { uri: Uri? ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch {
                val json = PrefsHelper.exportCustomPresetsToJson(context)
                val count = PrefsHelper.getCustomPresets(context).size
                val ok = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
                backupStatusIsError = !ok
                backupStatus = if (ok) {
                    context.resources.getQuantityString(R.plurals.settings_export_preset_success, count, count)
                } else {
                    exportFailedMsg
                }
            }
        }
        // Batch 114: filter 2 mime type (bukan cuma "application/json") — sebagian
        // file manager/OEM SAF provider salah tag file .json sebagai "text/plain",
        // kalau filter cuma 1 type file hasil ekspor sendiri bisa "hilang" dari daftar
        // picker di device tertentu (bukan hipotetis, bug SAF yang cukup umum).
        val importLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    try {
                        val text = context.contentResolver.openInputStream(uri)
                            ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        if (text != null) PrefsHelper.importCustomPresetsFromJson(context, text)
                        else PrefsHelper.ImportResult(false, 0)
                    } catch (_: Exception) {
                        PrefsHelper.ImportResult(false, 0)
                    }
                }
                backupStatusIsError = !result.success
                backupStatus = if (result.success) {
                    context.resources.getQuantityString(
                        R.plurals.settings_import_preset_success, result.importedCount, result.importedCount
                    )
                } else {
                    importFailedMsg
                }
            }
        }

        val debugLogFailedMsg = stringResource(R.string.settings_debuglog_failed)
        var debugLogStatus by rememberSaveable { mutableStateOf<String?>(null) }
        var debugLogStatusIsError by rememberSaveable { mutableStateOf(false) }
        var debugLogBusy by remember { mutableStateOf(false) }
        var statsTotalMs by remember {
            mutableLongStateOf(PrefsHelper.getUsageTotalMs(context) + AudioEnhancerService.currentSessionMs())
        }
        var statsStartCount by remember { mutableIntStateOf(PrefsHelper.getUsageStartCount(context)) }
        var statsTopPreset by remember { mutableStateOf(PrefsHelper.getTopPreset(context)) }
        when (dataPage) {
            DATA_PAGE_BACKUP -> {
        SectionLabel(text = stringResource(R.string.settings_backup_section_title))
            SkeuCard {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    Text(
                        stringResource(R.string.settings_backup_section_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalSkeuTokens.current.mutedText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SkeuOutlinedButton(
                        onClick = {
                            if (PrefsHelper.getCustomPresets(context).isEmpty()) {
                                backupStatusIsError = true
                                backupStatus = exportEmptyMsg
                            } else {
                                exportLauncher.launch("boomly_presets_backup.json")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.settings_export_preset_button))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SkeuOutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.settings_import_preset_button))
                    }
                    if (backupStatus != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            backupStatus ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (backupStatusIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            }
            DATA_PAGE_DEBUG -> {
            // Batch 240: ekspor log debug (logcat milik app sendiri) — tanpa adb/PC/izin. File ditulis di Dispatchers.IO.
        SectionLabel(text = stringResource(R.string.settings_debuglog_section_title))
            SkeuCard {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    Text(
                        stringResource(R.string.settings_debuglog_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalSkeuTokens.current.mutedText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    // Batch 484: berlaku saat UI ditutup berikutnya (layanan membaca pilihan ini sebelum menghentikan perekam).
                    var logBackground by remember { mutableStateOf(PrefsHelper.getLogRingBackground(context)) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = logBackground,
                                onValueChange = {
                                    logBackground = it
                                    PrefsHelper.setLogRingBackground(context, it)
                                },
                                role = Role.Switch
                            )
                            .padding(vertical = 4.dp)
                    ) {
                        SettingsSwitchText(R.string.settings_debuglog_background_title, R.string.settings_debuglog_background_desc, logBackground)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SkeuOutlinedButton(
                        onClick = {
                            debugLogBusy = true
                            scope.launch {
                                val savedPath = withContext(Dispatchers.IO) { DebugLogExporter.export(context) }
                                debugLogStatusIsError = savedPath == null
                                debugLogStatus = if (savedPath != null) {
                                    context.getString(R.string.settings_debuglog_saved, savedPath)
                                } else {
                                    debugLogFailedMsg
                                }
                                debugLogBusy = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !debugLogBusy
                    ) {
                        Text(stringResource(R.string.settings_debuglog_button))
                    }
                    if (debugLogStatus != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            debugLogStatus ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (debugLogStatusIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            }
            DATA_PAGE_STATS -> {
            // Batch 154 (Fase 8 E "Analytics lokal", Fase 9 M5): statistik pemakaian 100% on-device.
            // Snapshot SEKALI saat layar dibuka (bukan ticking live; 0 timer/loop) dari `PrefsHelper`
            // + `AudioEnhancerService.currentSessionMs()` (sesi yang sedang berjalan). Format teks
            // lewat fungsi non-composable di bawah (plurals via Context, bukan LocalContext di sini).
        SectionLabel(text = stringResource(R.string.settings_stats_section_title))
            SkeuCard {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    StatsRow(stringResource(R.string.settings_stats_total_label), formatUsageDuration(context, statsTotalMs))
                    Spacer(modifier = Modifier.height(8.dp))
                    StatsRow(stringResource(R.string.settings_stats_starts_label), formatUsageTimes(context, statsStartCount))
                    Spacer(modifier = Modifier.height(8.dp))
                    StatsRow(
                        stringResource(R.string.settings_stats_top_label),
                        statsTopPreset?.first ?: stringResource(R.string.settings_stats_none),
                        statsTopPreset?.let { formatUsageTimes(context, it.second) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        stringResource(R.string.settings_stats_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalSkeuTokens.current.mutedText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SkeuOutlinedButton(
                        onClick = {
                            PrefsHelper.resetUsageStats(context)
                            AudioEnhancerService.restartSessionClock()
                            statsTotalMs = 0L
                            statsStartCount = 0
                            statsTopPreset = null
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.settings_stats_reset))
                    }
                }
            }
            }
            else -> {
                // Batch 404: tab Data = 3 ubin padat (tanpa gulir); tiap ubin membuka halaman penuh berisi kartu lama, dipindah UTUH.
                val primary = MaterialTheme.colorScheme.primary
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KontrolNavTile(
                        stringResource(R.string.settings_backup_section_title),
                        stringResource(R.string.settings_data_nav_backup),
                        Icons.Filled.Backup,
                        primary,
                        compact = true
                    ) { dataPage = DATA_PAGE_BACKUP }
                    KontrolNavTile(
                        stringResource(R.string.settings_debuglog_section_title),
                        stringResource(R.string.settings_data_nav_debuglog),
                        Icons.Filled.BugReport,
                        primary,
                        compact = true
                    ) { dataPage = DATA_PAGE_DEBUG }
                    KontrolNavTile(
                        stringResource(R.string.settings_stats_section_title),
                        "${formatUsageDuration(context, statsTotalMs)} · ${formatUsageTimes(context, statsStartCount)}",
                        Icons.Filled.Equalizer,
                        primary,
                        compact = true
                    ) { dataPage = DATA_PAGE_STATS }
                }
            }
        }
        }
        }
    }
}

/** Batch 154: 1 baris statistik — label (redup) kiri, nilai (tebal) kanan. Batch 288: [detail] opsional =
 *  baris kedua redup di bawah nilai (jumlah pemakaian preset), supaya "N kali" tidak terpisah sendirian
 *  ke baris berikutnya saat nilai panjang dibungkus. */
// Batch 359: swipe lintas tab Pengaturan (4 tab: Aplikasi/Waktu/Audio/Data). Ambang jarak geser (dp) supaya tak pindah tab tak sengaja.
private const val SETTINGS_TAB_SWIPE_THRESHOLD_DP = 56
private const val SETTINGS_TAB_LAST_INDEX = 3

// Batch 404: halaman tab Data (rememberSaveable): 0 = 3 ubin (tab), 1 = Cadangkan Preset, 2 = Log Debug, 3 = Statistik Pemakaian.
private const val DATA_PAGE_HUB = 0
private const val DATA_PAGE_BACKUP = 1
private const val DATA_PAGE_DEBUG = 2
private const val DATA_PAGE_STATS = 3

// Murni: +1 = tab berikutnya (geser KIRI), -1 = sebelumnya (geser KANAN), 0 = belum lewat ambang. Ujung tanpa wrap-around (coerceIn di pemanggil).
private fun settingsSwipeDelta(totalDragPx: Float, thresholdPx: Float): Int = when {
    totalDragPx <= -thresholdPx -> 1
    totalDragPx >= thresholdPx -> -1
    else -> 0
}

private const val VERSION_ARROW_ID = "versionArrow"

/** Batch 299 (laporan user: panah di "Update ditemukan: v332 -> v333" tampil sebagai glyph aneh): panah Unicode di
 *  string TIDAK ada di font sistem sebagian HP. String kini memuat penanda `UpdateManager.ARROW_MARKER`; di sini
 *  penanda itu diganti ikon vektor sebaris (`Icons.AutoMirrored.Filled.ArrowForward`, ikut arah RTL, warna = warna
 *  teks), jadi tampilannya tak bergantung pada font. Tanpa penanda = teks apa adanya. */
@Composable
private fun VersionArrowText(text: String, color: Color) {
    val style = MaterialTheme.typography.bodySmall
    val parts = UpdateManager.splitAtArrow(text)
    if (parts == null) {
        Text(text, style = style, color = color)
        return
    }
    val annotated = buildAnnotatedString {
        append(parts.first)
        appendInlineContent(VERSION_ARROW_ID, "\u2192") // teks alternatif untuk pembaca layar; yang digambar = ikon
        append(parts.second)
    }
    val inlineContent = remember(color) {
        mapOf(
            VERSION_ARROW_ID to InlineTextContent(
                Placeholder(width = 1.2.em, height = 1.em, placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.fillMaxSize()
                )
            }
        )
    }
    Text(annotated, style = style, color = color, inlineContent = inlineContent)
}

@Composable
private fun StatsRow(label: String, value: String, detail: String? = null) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = LocalSkeuTokens.current.mutedText,
            modifier = Modifier.weight(1f)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            if (detail != null) {
                Text(
                    detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalSkeuTokens.current.mutedText,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/** Batch 154: durasi aktif → "X jam Y menit" (plurals per bahasa); <1 menit → teks khusus. */
private fun formatUsageDuration(context: Context, durationMs: Long): String {
    val totalMinutes = durationMs / 60_000L
    if (totalMinutes < 1L) return context.getString(R.string.settings_stats_less_than_minute)
    val hours = (totalMinutes / 60L).toInt()
    val minutes = (totalMinutes % 60L).toInt()
    val res = context.resources
    val hoursText = res.getQuantityString(R.plurals.settings_stats_hours, hours, hours)
    val minutesText = res.getQuantityString(R.plurals.settings_stats_minutes, minutes, minutes)
    return when {
        hours == 0 -> minutesText
        minutes == 0 -> hoursText
        else -> "$hoursText $minutesText"
    }
}

/** Batch 154: "N kali" / "N time(s)" lewat plurals. */
private fun formatUsageTimes(context: Context, count: Int): String =
    context.resources.getQuantityString(R.plurals.settings_stats_times, count, count)

/** Batch 122: 1 baris kategori route — chip "Tidak ada" + 1 chip per preset custom,
 *  dibungkus `FlowRow` (Batch 360, anti-scrolling: tanpa geser horizontal). Styling FilterChip disamakan persis dengan
 *  chip preset di `BoosterScreen.kt` (selected = filled primary, unselected = outline
 *  transparan) — 0 token warna baru. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AutoProfileRouteRow(label: String, presetNames: List<String>, selected: String?, onSelect: (String?) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (LocalSkeuTokens.current.depth != null) Modifier.padding(vertical = 7.dp) else Modifier),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Batch 184: pil fisik di tema berkedalaman fisik; tema lain = FilterChip lama (lambda `legacy`).
            SkeuPresetPill(
                selected = selected == null,
                onClick = { onSelect(null) },
                label = stringResource(R.string.settings_auto_profile_none)
            ) {
            FilterChip(
                selected = selected == null,
                onClick = { onSelect(null) },
                label = { Text(stringResource(R.string.settings_auto_profile_none)) },
                shape = RoundedCornerShape(50),
                border = if (selected == null) null else BorderStroke(1.dp, LocalSkeuTokens.current.mutedText.copy(alpha = 0.35f)),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.Transparent,
                    labelColor = LocalSkeuTokens.current.mutedText,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.White
                )
            )
            }
            presetNames.forEach { name ->
                val isSelected = selected == name
                SkeuPresetPill(selected = isSelected, onClick = { onSelect(name) }, label = name) {
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(name) },
                    label = { Text(name) },
                    shape = RoundedCornerShape(50),
                    border = if (isSelected) null else BorderStroke(1.dp, LocalSkeuTokens.current.mutedText.copy(alpha = 0.35f)),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.Transparent,
                        labelColor = LocalSkeuTokens.current.mutedText,
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    )
                )
                }
            }
        }
    }
}

/** Batch 119: 1 baris tombol durasi Sleep timer (lebar sama rata). */
@Composable
private fun SleepTimerDurationRow(minutes: List<Int>, enabled: Boolean, onPick: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        minutes.forEach { m ->
            SkeuOutlinedButton(
                onClick = { onPick(m) },
                enabled = enabled,
                modifier = Modifier.weight(1f),
                // Batch 288: padding horizontal 24dp (bawaan) menyisakan ~50dp utk label di grid 3 kolom ->
                // "15 mnt" terpecah jadi 2 baris rata kiri. 8dp + rata tengah = 1 baris.
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Text(
                    stringResource(R.string.settings_sleep_timer_minutes_short, m),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Batch 207: pilihan hari aktif jadwal — 7 pil (Senin..Minggu, nama singkat ikut bahasa aplikasi) dalam `FlowRow`
 *  yang membungkus ke baris berikut (Batch 360, pola SAMA `AutoProfileRouteRow`). [daysMask]: bit 0 = Minggu .. bit 6 = Sabtu
 *  (= `Calendar.DAY_OF_WEEK - 1`); [onToggle] menerima indeks bit yang diketuk. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScheduleDaysRow(label: String, daysMask: Int, onToggle: (Int) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val dayNames = remember(locale) { java.text.DateFormatSymbols.getInstance(locale).shortWeekdays }
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (LocalSkeuTokens.current.depth != null) Modifier.padding(vertical = 7.dp) else Modifier),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Urutan tampil Senin..Minggu; `shortWeekdays` berindeks 1 = Minggu (bit + 1).
            intArrayOf(1, 2, 3, 4, 5, 6, 0).forEach { bit ->
                val isSelected = ((daysMask shr bit) and 1) == 1
                val name = dayNames[bit + 1]
                SkeuPresetPill(selected = isSelected, onClick = { onToggle(bit) }, label = name) {
                    FilterChip(
                        selected = isSelected,
                        onClick = { onToggle(bit) },
                        label = { Text(name) },
                        shape = RoundedCornerShape(50),
                        border = if (isSelected) null else BorderStroke(1.dp, LocalSkeuTokens.current.mutedText.copy(alpha = 0.35f)),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.Transparent,
                            labelColor = LocalSkeuTokens.current.mutedText,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }
    }
}

/** Batch 134: 1 baris jadwal — label kiri, tombol jam kanan (TimePickerDialog platform,
 *  format 12/24 jam ikut setelan sistem). Hasil dikembalikan sebagai menit-dalam-hari. */
@Composable
private fun ScheduleTimeRow(label: String, minutesOfDay: Int, onPick: (Int) -> Unit) {
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        SkeuOutlinedButton(onClick = {
            android.app.TimePickerDialog(
                context,
                { _, hour, minute -> onPick(hour * 60 + minute) },
                minutesOfDay / 60,
                minutesOfDay % 60,
                android.text.format.DateFormat.is24HourFormat(context)
            ).show()
        }) {
            // Batch 357: format sekali per nilai (bukan tiap rekomposisi).
            val timeLabel = remember(minutesOfDay) {
                String.format(java.util.Locale.ROOT, "%02d:%02d", minutesOfDay / 60, minutesOfDay % 60)
            }
            Text(timeLabel)
        }
    }
}

/** Batch 357: pilihan durasi Timer Tidur sebagai konstanta (instance sama tiap rekomposisi -> `SleepTimerDurationRow` bisa di-skip). */
private val SLEEP_MINUTES_SHORT: List<Int> = listOf(15, 30, 45)
private val SLEEP_MINUTES_LONG: List<Int> = listOf(60, 90, 120)

/** Batch 119: sisa waktu -> "mm:ss" (< 1 jam) atau "h:mm:ss". */
private fun formatSleepRemaining(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val sec = totalSec % 60L
    return if (h > 0L) String.format(java.util.Locale.ROOT, "%d:%02d:%02d", h, m, sec)
    else String.format(java.util.Locale.ROOT, "%02d:%02d", m, sec)
}

/** Batch 472: judul + sakelar di satu baris, deskripsi selebar kartu di bawahnya (pola ubin sakelar B471). Aksi ketuk tetap milik baris induk. */
@Composable
private fun SettingsSwitchText(titleRes: Int, descRes: Int, checked: Boolean) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(titleRes),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f).padding(end = 12.dp)
            )
            SkeuSwitch(checked = checked, onCheckedChange = null)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(stringResource(descRes), style = MaterialTheme.typography.bodySmall, color = LocalSkeuTokens.current.mutedText)
    }
}
