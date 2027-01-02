@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.audioenhancer.booster

// Batch 16: dipecah dari MainActivity.kt (God Activity split, audit High-priority item).
// Berisi layar utama (BoosterScreen) + composable pendukungnya yang SPESIFIK ke layar ini
// (ServiceStatusBadge, PowerToggleRow, CrashBanner, EqualizerSection, Preset). Semua
// tetap `private` (dipakai cuma di dalam file ini) KECUALI `BoosterScreen` sendiri
// (dipanggil dari MainActivity.kt) dan `formatFreqLabel` (sudah `internal` sebelumnya,
// ada test unit-nya di FormatFreqLabelTest.kt). Komponen visual generik (SkeuCard dkk)
// ada di SkeuomorphicComponents.kt.
// Batch 31: ThemeModeToggle DIHAPUS — app WAJIB dark-mode, tidak ada lagi pilihan
// terang/ikuti sistem (lihat PROJECT_STATE.md).

import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.FrameLayout
import androidx.compose.ui.res.colorResource
import androidx.compose.material.icons.filled.Widgets
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.core.content.ContextCompat
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
private fun ServiceStatusBadge(onRestartService: () -> Unit = {}) {
    var isRunning by remember { mutableStateOf(AudioEnhancerService.isRunning) }
    val haptics = rememberAppHaptics()
    val lifecycleOwner = LocalContext.current as? LifecycleOwner

    // Cek status tiap 1 detik selagi layar ini terbuka, biar badge selalu akurat.
    // Batch 452: polling hanya selagi layar terlihat (STARTED); di latar belakang tidak ada wake-up.
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner?.lifecycle?.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                isRunning = AudioEnhancerService.isRunning
                kotlinx.coroutines.delay(1000)
            }
        }
    }

    val statusTint = if (isRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    SkeuTintedCard(tint = statusTint, anchor = true) {
        // Batch 294: tombol "Nyalakan Lagi" dipindah ke BARIS DI BAWAH teks (rata kanan). Sebelumnya satu Row dgn teks
        // `weight(1f)`: tombol berlabel panjang memakan ~separuh lebar sehingga teks status terperas ke kolom sempit
        // dan patah 5 baris ("Service tidak / berjalan — / mungkin / dimatikan lewat / notifikasi", screenshot v293).
        // Saat service jalan tidak ada tombol, jadi tata letak sama persis seperti sebelumnya.
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (isRunning) Color(0xFF30D158) else Color(0xFFFF453A))
                )
                Text(
                    if (isRunning) stringResource(R.string.status_running)
                    else stringResource(R.string.status_not_running),
                    style = MaterialTheme.typography.bodySmall,
                    // Batch 289: teks = `onSurface`, BUKAN `statusTint` (warna utama tema di atas pelat yang sudah
                    // di-tint warna yang sama = kontras rendah, ~2,5:1). Status tetap terbaca dari titik hijau/merah + tint pelat.
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
            if (!isRunning) {
                // Batch 24: ripple Material3 default dimatikan, konsisten sama
                // SkeuPowerButton (Batch 15) — feedback tekan sekarang murni dari
                // scale (SkeuPowerButton), bukan ripple, di SELURUH komponen interaktif.
                CompositionLocalProvider(LocalIndication provides NoRippleIndication) {
                    SkeuButton(onClick = {
                        onRestartService()
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }) {
                        Text(stringResource(R.string.restart_service))
                    }
                }
            }
        }
    }
}

/** Batch 13: tombol toggle utama "Aktif/Nonaktif" — porting 1:1 dari `.power-row`/`.power-btn`
 *  di docs/preview/current.html. State polling isRunning SENGAJA dibuat independen dari
 *  ServiceStatusBadge (pola yang sama, duplikasi kecil disengaja) supaya composable ini
 *  tetap berdiri sendiri dan tidak mengubah perilaku badge yang sudah ada.
 *  Aksi start/stop pakai AudioEnhancerService.requestStart/requestStop — fungsi yang sama
 *  dipakai ShortcutHelper (long-press ikon launcher) & QuickToggleTileService, jadi semua
 *  entry point toggle konsisten satu sumber kebenaran. */
@Composable
private fun PowerToggleRow() {
    val context = LocalContext.current
    val haptics = rememberAppHaptics()
    var isRunning by remember { mutableStateOf(AudioEnhancerService.isRunning) }
    val lifecycleOwner = context as? LifecycleOwner

    // Batch 452: polling hanya selagi layar terlihat (STARTED); di latar belakang tidak ada wake-up.
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner?.lifecycle?.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                isRunning = AudioEnhancerService.isRunning
                kotlinx.coroutines.delay(1000)
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SkeuPowerButton(
            pressed = isRunning,
            ringColor = if (isRunning) MaterialTheme.colorScheme.primary else null,
            onClick = {
                if (isRunning) AudioEnhancerService.requestStop(context)
                else AudioEnhancerService.requestStart(context)
                isRunning = !isRunning
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            contentDescription = stringResource(R.string.cd_power_toggle)
        ) {
            Icon(
                Icons.Filled.PowerSettingsNew,
                contentDescription = null,
                tint = if (isRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(26.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (isRunning) stringResource(R.string.power_toggle_on_label) else stringResource(R.string.power_toggle_off_label),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                if (isRunning) stringResource(R.string.power_toggle_on_desc) else stringResource(R.string.power_toggle_off_desc),
                style = MaterialTheme.typography.bodySmall,
                color = LocalSkeuTokens.current.mutedText
            )
        }
        ObsidianSlot(R.drawable.obs_art_power, 80.dp, 59.dp)
    }
}
private data class Preset(
    val label: String,
    val bass: Float,
    val virtualizer: Float,
    val loudness: Float,
    // Batch 136 (merge dari sesi paralel, aslinya "Batch 128" cabang lain — lihat
    // PROJECT_STATE.md "Rekonsiliasi cabang paralel"): opsional, sama semantik dengan
    // PrefsHelper.CustomPreset.eqBands (Batch 63) — KOSONG (default) = preset ini TIDAK
    // punya opini soal EQ, applyPreset() reset ke flat (perilaku asli; sejak Batch 160 SEMUA
    // 9 preset built-in punya eqBands, jalur kosong tinggal cadangan). Kalau ADA, urutan sesuai AudioEnhancerService.FALLBACK_EQ_BANDS_HZ
    // (60/230/910/3600/14000 Hz — device dgn band count beda tetap aman, lihat getOrElse
    // di applyPreset()). Nilai mB sengaja dijaga konservatif (maks ±800) karena beda dgn
    // Bass/Virtualizer (kontrak platform 0..1000, Batch 60), rentang band EQ
    // device-specific — fallback aman -1500..1500 kalau Equalizer.bandLevelRange gagal
    // dibaca (AudioEnhancerService.getEqualizerLevelRange()).
    val eqBands: List<Int> = emptyList()
)

/** Batch 26: batas panjang nama custom preset — lihat komentar di pemakaiannya
 *  (dialog simpan preset) buat alasan lengkap. */
private const val PRESET_NAME_MAX_LENGTH = 24
/** Heads-up kecil kalau app sempat crash sejak terakhir dibuka — sebelum ini,
 *  satu-satunya jejak crash adalah notifikasi "aktif" yang tiba-tiba hilang tanpa
 *  penjelasan. Cuma muncul sekali per insiden (ditandai "sudah dilihat" saat ditutup). */
@Composable
private fun CrashBanner(onCrashLogsDeleted: () -> Unit = {}) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Batch 163 (guard Thread Safety): semua akses crash log (query MediaStore, baca isi,
    // tandai-dilihat, hapus) dulu jalan LANGSUNG di Main thread (komposisi/onClick). Sekarang
    // semuanya di Dispatchers.IO; banner muncul begitu hasil baca siap (state awal null = tak
    // tampil). Tulis yang harus tuntas (tandai-dilihat/hapus) pakai NonCancellable supaya tak
    // batal kalau layar keburu ditinggalkan.
    var crashEntry by remember { mutableStateOf<CrashLogger.CrashLogEntry?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        crashEntry = withContext(Dispatchers.IO) {
            if (CrashLogger.hasUnseenCrash(context)) CrashLogger.latestCrashLog(context) else null
        }
    }
    val entry = crashEntry ?: return

    fun dismiss() {
        showDialog = false
        crashEntry = null
        scope.launch {
            withContext(NonCancellable + Dispatchers.IO) { CrashLogger.markCrashSeen(context) }
        }
    }

    SkeuTintedCard(tint = MaterialTheme.colorScheme.error) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Filled.BugReport, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
            Text(
                stringResource(R.string.crash_banner_body),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            SkeuTextButton(onClick = { showDialog = true }) {
                Text(stringResource(R.string.crash_view_button))
            }
        }
    }

    if (showDialog) {
        var crashText by remember(entry) { mutableStateOf("") }
        LaunchedEffect(entry) {
            crashText = withContext(Dispatchers.IO) { entry.readText(context) }
        }
        SkeuAlertDialog(
            onDismissRequest = { dismiss() },
            title = { Text(stringResource(R.string.crash_dialog_title)) },
            text = {
                Text(
                    crashText,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .heightIn(max = 300.dp)
                        .verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                SkeuTextButton(onClick = {
                    showDialog = false
                    crashEntry = null
                    scope.launch {
                        withContext(NonCancellable + Dispatchers.IO) {
                            CrashLogger.deleteAllLogs(context)
                            CrashLogger.markCrashSeen(context)
                        }
                        onCrashLogsDeleted()
                    }
                }) { Text(stringResource(R.string.crash_delete_button)) }
            },
            dismissButton = {
                SkeuTextButton(onClick = { dismiss() }) {
                    Text(stringResource(R.string.crash_dismiss_button))
                }
            }
        )
    }
}
/** Batch 62 (roadmap Fase 0 #4 lanjutan): banner peringatan + tombol retry, tampil HANYA
 *  kalau ADA effect (bass/virtualizer/equalizer/loudness) berstatus CONTROL_LOST/FAILED.
 *  Surface `BoosterViewModel.retryControlAcquisition()` (baru, wrapper tipis ke
 *  `AudioEnhancerService.retryControlAcquisition()` Batch 61) — fungsi Service itu SUDAH
 *  ADA sejak Batch 61 tapi BELUM PERNAH punya pemanggil (bukan watchdog, bukan UI), murni
 *  menggantung. Pola identik ServiceStatusBadge/CrashBanner di atas (SkeuTintedCard tint
 *  warning + tombol, TIDAK ada mekanisme polling baru — banner ini otomatis hilang begitu
 *  effect terkait balik ENABLED/AVAILABLE lewat polling 1 detik BoosterViewModel yang sudah
 *  ada sejak Batch 58). TIDAK ADA jaminan tombol ini berhasil (arbitration priority Android
 *  di luar kendali app, sudah didokumentasikan panjang di `retryControlAcquisition()` Service)
 *  — makanya pesan snackbar SENGAJA bilang "dicoba", bukan "berhasil". */
/** Batch 355: syarat yang sama dengan `states.any { CONTROL_LOST || FAILED }` lama, tanpa membuat List tiap rekomposisi. */
private fun needsControlRecovery(
    bass: AudioEnhancerService.EffectState,
    virtualizer: AudioEnhancerService.EffectState,
    loudness: AudioEnhancerService.EffectState,
    equalizer: AudioEnhancerService.EffectState,
    compressor: AudioEnhancerService.EffectState
): Boolean = isLostOrFailed(bass) || isLostOrFailed(virtualizer) || isLostOrFailed(loudness) ||
    isLostOrFailed(equalizer) || isLostOrFailed(compressor)

private fun isLostOrFailed(state: AudioEnhancerService.EffectState): Boolean =
    state == AudioEnhancerService.EffectState.CONTROL_LOST || state == AudioEnhancerService.EffectState.FAILED

@Composable
private fun ControlRecoveryBanner(
    // Batch 355 (audit anti-jank): sebelumnya `states: List<EffectState>` dibangun `listOf(...)` tiap rekomposisi dan List = parameter tak stabil
    // (banner tak pernah bisa dilewati). Kini Boolean (stabil) yang dihitung pemanggil dari 5 state yang sama.
    needsRecovery: Boolean,
    onRetryControl: () -> Boolean,
    onRetryAttempted: () -> Unit
) {
    if (!needsRecovery) return
    val haptics = rememberAppHaptics()

    SkeuTintedCard(tint = MaterialTheme.colorScheme.error) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Filled.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp)
            )
            Text(
                stringResource(R.string.control_recovery_message),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            CompositionLocalProvider(LocalIndication provides NoRippleIndication) {
                SkeuTextButton(onClick = {
                    onRetryControl()
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onRetryAttempted()
                }) {
                    Text(stringResource(R.string.control_recovery_button))
                }
            }
        }
    }
}

/** Fase 0 item #9 (PROJECT_STATE.md TODO/ROADMAP): state "Output-changed" — sebelumnya
 *  `AudioEnhancerService.lastOutputRouteDescription` (Batch 83) sudah dicatat tiap route
 *  audio pindah (Bluetooth/wired/speaker) tapi TIDAK PERNAH disurface ke UI manapun (gap
 *  eksplisit yang diminta ditutup). BEDA SENGAJA dari ControlRecoveryBanner: ini informasi
 *  netral ("route berubah, effect di-nudge ulang otomatis"), BUKAN kegagalan — makanya tint
 *  primary/info (bukan `MaterialTheme.colorScheme.error`) dan tombol "Oke" dismiss biasa
 *  (bukan retry). Auto-muncul lagi kalau route BERUBAH LAGI ke deskripsi berbeda meski user
 *  sudah dismiss sebelumnya (state `outputRouteInfoDismissed` di-reset oleh ViewModel saat
 *  deteksi route baru, lihat `BoosterViewModel.kt`) — TIDAK muncul berulang untuk route yang
 *  SAMA persis. Belum ada pemanggil `retryControlAcquisition()` di sini SENGAJA: nudge
 *  ringan (`enableEffects()`) sudah otomatis jalan di `onOutputRouteChanged()` Service,
 *  banner ini murni info, kalau nudge itu tidak cukup jalur CONTROL_LOST/FAILED yang
 *  menangkap (ControlRecoveryBanner tetap muncul terpisah, tidak digantikan). */
@Composable
private fun OutputRouteBanner(
    routeInfo: String?,
    dismissed: Boolean,
    onDismiss: () -> Unit
) {
    if (routeInfo == null || dismissed) return
    val haptics = rememberAppHaptics()

    SkeuTintedCard(tint = MaterialTheme.colorScheme.primary) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Filled.SurroundSound,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                stringResource(R.string.output_route_changed_message, routeInfo),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            CompositionLocalProvider(LocalIndication provides NoRippleIndication) {
                SkeuTextButton(onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onDismiss()
                }) {
                    Text(stringResource(R.string.output_route_changed_dismiss))
                }
            }
        }
    }
}

/** Fitur baru: in-app update (UpdateManager.kt), diminta user eksplisit ("Tambahkan
 *  konfigurasi update langsung dalam aplikasinya"). Pola SAMA seperti CrashBanner/
 *  ControlRecoveryBanner di atas (SkeuTintedCard + Row icon+teks+tombol), tapi tint
 *  `primary` (BUKAN error) — ini notifikasi netral, beda dari 2 banner lain yang
 *  keduanya soal masalah. `updateInfo` null = banner disembunyikan total (return
 *  awal). 2 sub-state kalau ADA update: (1) belum/sedang diunduh -> tombol
 *  "Unduh & Pasang", disembunyikan SELAGI `downloadProgress` != null (progress bar
 *  tampil sebagai gantinya — guard dobel-tap juga sudah ada di ViewModel); (2) sudah
 *  pernah selesai diunduh (`hasDownloadedUpdate`, mis. installer sistem sempat
 *  di-dismiss user) -> tombol jadi "Pasang Sekarang", TANPA unduh ulang. Batch 299: di bawah baris utama
 *  tampil snapshot changelog (`UpdateInfo.releaseNotes`) seperti kartu Pengaturan. */
@Composable
private fun UpdateBanner(
    updateInfo: UpdateManager.UpdateInfo?,
    downloadProgress: Float?,
    installing: Boolean,
    hasDownloadedUpdate: Boolean,
    onDownload: () -> Unit,
    onReinstall: () -> Unit
) {
    val haptics = rememberAppHaptics()
    val info = updateInfo ?: return

    SkeuTintedCard(tint = MaterialTheme.colorScheme.primary) {
        Column(modifier = Modifier.padding(12.dp).fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UpdateBannerIcon()
                Text(
                    stringResource(R.string.update_banner_message, info.versionName),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                if (downloadProgress == null && !installing) {
                    CompositionLocalProvider(LocalIndication provides NoRippleIndication) {
                        SkeuTextButton(onClick = {
                            // Batch 413: ripple sengaja mati, jadi ketukan diberi getaran + banner langsung berganti ke progres/"Memasang".
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (hasDownloadedUpdate) onReinstall() else onDownload()
                        }) {
                            Text(
                                stringResource(
                                    if (hasDownloadedUpdate) R.string.update_install_button
                                    else R.string.update_download_button
                                )
                            )
                        }
                    }
                }
            }
            // Batch 299: snapshot changelog di banner (sebelumnya hanya kartu Pengaturan yang menampilkannya) —
            // label + ringkasan 1-baris yang SAMA (`UpdateInfo.releaseNotes`, string `settings_whats_new_label`).
            // Kosong (body Release kosong/format tak terduga) = baris disembunyikan, banner seperti semula.
            if (info.releaseNotes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    stringResource(R.string.settings_whats_new_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(info.releaseNotes, style = MaterialTheme.typography.bodySmall)
            }
            if (installing) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text(
                    stringResource(R.string.update_installing_label),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            } else if (downloadProgress != null) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(progress = { downloadProgress }, modifier = Modifier.fillMaxWidth())
                Text(
                    stringResource(R.string.update_downloading_label, (downloadProgress * 100).toInt()),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

/** Batch 271 (request user: opsi 2 "kartu mandiri kecil", setelah Reverb dicabut B270): kartu izin `DUMP` lewat Shizuku. Izin ini masih
 *  dipakai probe `dumpsys` untuk mengikat 5 efek utama ke sesi pemutar (B257), tetapi tombolnya ikut hilang bersama kartu Reverb.
 *  Murni UI di atas pengendali `ShizukuGrant` (state `access` dibaca langsung; aksi = `enable`/`openShizukuOrDownload`), TANPA
 *  parameter baru di `BoosterScreen`, tanpa menyentuh service/serah-terima/Effect Guard. Pendengar Shizuku dipasang selama kartu
 *  tampil (`start`/`stop` berpasangan) dan status dibaca ulang tiap ON_RESUME (user baru kembali dari aplikasi Shizuku). */
@Composable
private fun DumpAccessCard() {
    val context = LocalContext.current
    val haptics = rememberAppHaptics()
    val access = ShizukuGrant.access

    DisposableEffect(context) {
        ShizukuGrant.start(context)
        val lifecycle = (context as? LifecycleOwner)?.lifecycle
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) ShizukuGrant.onResume(context)
        }
        lifecycle?.addObserver(observer)
        onDispose {
            lifecycle?.removeObserver(observer)
            ShizukuGrant.stop()
        }
    }

    val button = DumpCardPolicy.button(access)
    val buttonLabel = when (button) {
        DumpCardButton.INSTALL -> R.string.dump_button_install
        DumpCardButton.OPEN -> R.string.dump_button_open
        DumpCardButton.ENABLE -> R.string.dump_button_enable
        DumpCardButton.RETRY -> R.string.dump_button_retry
        DumpCardButton.NONE -> null
    }
    val statusText = when (access) {
        ReverbAccess.GRANTED -> R.string.dump_status_granted
        ReverbAccess.NOT_INSTALLED -> R.string.dump_status_not_installed
        ReverbAccess.NOT_RUNNING -> R.string.dump_status_not_running
        ReverbAccess.READY -> R.string.dump_status_ready
        ReverbAccess.WORKING -> R.string.dump_status_working
        ReverbAccess.DENIED -> R.string.dump_status_denied
        ReverbAccess.FAILED -> R.string.dump_status_failed
    }

    SkeuCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text(stringResource(R.string.dump_card_title), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(stringResource(R.string.dump_card_body), style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(10.dp))
            if (access == ReverbAccess.GRANTED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Text(stringResource(statusText), style = MaterialTheme.typography.bodySmall)
                }
            } else {
                Text(stringResource(statusText), style = MaterialTheme.typography.bodySmall)
                if (buttonLabel != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    SkeuOutlinedButton(onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        when (button) {
                            DumpCardButton.INSTALL, DumpCardButton.OPEN -> ShizukuGrant.openShizukuOrDownload(context)
                            DumpCardButton.ENABLE, DumpCardButton.RETRY -> ShizukuGrant.enable(context)
                            DumpCardButton.NONE -> Unit
                        }
                    }) {
                        Text(stringResource(buttonLabel))
                    }
                }
            }
        }
    }
}

/** Batch 120 (Fase 8E, part 2/2 - lihat PROJECT_STATE.md): render [levels] (0f..1f per
 *  elemen, panjang = [AudioEnhancerService.SPECTRUM_BAND_COUNT]) sebagai bar vertikal
 *  rapat. BUKAN `animate*AsState` — [levels] sendiri sudah berubah ~20x/detik dari loop
 *  poll ViewModel (lihat BoosterViewModel), animasi tambahan di sini cuma nambah lag,
 *  bukan bikin lebih halus. Murni `Canvas` primitif, TIDAK ada state/remember di dalam
 *  fungsi ini sendiri. Batch 158: [levels] adalah PROVIDER dan dibaca di dalam lambda gambar
 *  `Canvas` — tiap update state hanya memicu redraw bar, TIDAK merekomposisi BoosterScreen.
 */
@Composable
private fun SpectrumBars(
    levels: () -> FloatArray,
    color: Color,
    modifier: Modifier = Modifier,
    multiTone: Boolean = false
) {
    // Batch 189: `graphicsLayer()` = layer render sendiri — update ~20x/detik hanya me-rekam ulang bar,
    // bukan seluruh layer kartu pembungkus (permukaan pelat/bevel/grain ikut tergambar ulang).
    Canvas(modifier = modifier.graphicsLayer()) {
        val current = levels()
        if (current.isEmpty()) return@Canvas
        val gapFraction = 0.25f
        val barWidth = size.width / (current.size + (current.size - 1) * gapFraction)
        val gapWidth = barWidth * gapFraction
        current.forEachIndexed { i, raw ->
            val level = raw.coerceIn(0f, 1f)
            val barHeight = (size.height * level).coerceAtLeast(2f) // Batch 120: minimal 2px biar bar diam tetap kelihatan, bukan hilang total
            drawRoundRect(
                color = if (multiTone) subzeroTone(i * SUBZERO_TONE_COUNT / current.size) else color,
                topLeft = androidx.compose.ui.geometry.Offset(i * (barWidth + gapWidth), size.height - barHeight),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 3f, barWidth / 3f)
            )
        }
    }
}

// ===== Batch 394 (Aurora Borealis Fase 4): kit glyph statis (spesifikasi bagian E) — mahkota header + garis kompas. Hanya tema berornamen HUD
// (`DepthOrnamentKind.HUD`, kini Aurora Borealis); tema lain: tidak menggambar APA PUN (0 perubahan tata letak). Teks statis, tanpa animasi,
// tanpa state; hairline = `Box` ber-brush gradasi yang dibuat sekali (`remember`). Tanpa elipsis: baris glyph tak pernah membungkus (`maxLines = 1`,
// `softWrap = false`), hairline `weight(1f)` yang menyusut dulu bila ruang sempit/font besar.
private val AURORA_GLYPH_PROBE = listOf("✦", "◈", "❖", "✧", "┼")

/** Batch 394: apakah font sistem HP merender semua glyph kit (risiko kotak tofu, PROJECT_STATE Aurora Fase 4)? Diperiksa SEKALI per proses komposisi
 *  lewat `Paint.hasGlyph` (API 23+, minSdk 31); bila ada yang hilang, kit memakai pengganti ASCII `* + o`. */
@Composable
private fun rememberAuroraGlyphsSupported(): Boolean = remember {
    val probe = android.graphics.Paint()
    AURORA_GLYPH_PROBE.all { probe.hasGlyph(it) }
}

/** Batch 394: warna hairline kit glyph — `rail` -> `ring` (atau kebalikannya) dari `DepthOrnament` HUD. Dibuat sekali per spesifikasi. */
@Composable
private fun rememberAuroraHairlines(spec: DepthOrnament): Pair<Brush, Brush> = remember(spec) {
    val accent = spec.ring.copy(alpha = spec.ringAlpha)
    Pair(
        Brush.horizontalGradient(colors = listOf(Color.Transparent, spec.rail, accent)),
        Brush.horizontalGradient(colors = listOf(accent, spec.rail, Color.Transparent))
    )
}

/** Batch 394: mahkota header (`✦ ◈ ❖ ── AURORA BOREALIS ── ❖ ◈ ✦`) di bawah subjudul layar utama. Selain tema HUD = tidak menggambar apa pun. */
@Composable
internal fun AuroraGlyphCrown(modifier: Modifier = Modifier) {
    val spec = LocalSkeuTokens.current.depth?.ornament
    if (spec == null || spec.kind != DepthOrnamentKind.HUD) return
    val glyphs = rememberAuroraGlyphsSupported()
    val (leftLine, rightLine) = rememberAuroraHairlines(spec)
    val accent = spec.ring.copy(alpha = spec.ringAlpha)
    val label = LocalSkeuTokens.current.mutedText
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(if (glyphs) "✦ ◈ ❖" else "* + o", color = accent, style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
        Box(Modifier.weight(1f).height(1.dp).background(leftLine))
        Text(
            stringResource(R.string.theme_style_boreal_title).uppercase(),
            color = label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            softWrap = false
        )
        Box(Modifier.weight(1f).height(1.dp).background(rightLine))
        Text(if (glyphs) "❖ ◈ ✦" else "o + *", color = accent, style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
    }
}

/** Batch 394: garis kompas (`┼ ── ✧ ── ◈ ── ✧ ── ┼`) pemisah di bawah judul layar Pengaturan. Selain tema HUD = tidak menggambar apa pun. */
@Composable
internal fun AuroraGlyphCompass(modifier: Modifier = Modifier) {
    val spec = LocalSkeuTokens.current.depth?.ornament
    if (spec == null || spec.kind != DepthOrnamentKind.HUD) return
    val glyphs = rememberAuroraGlyphsSupported()
    val (leftLine, rightLine) = rememberAuroraHairlines(spec)
    val accent = spec.ring.copy(alpha = spec.ringAlpha)
    val style = MaterialTheme.typography.labelSmall
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(if (glyphs) "┼" else "+", color = accent, style = style, maxLines = 1, softWrap = false)
        Box(Modifier.weight(1f).height(1.dp).background(leftLine))
        Text(if (glyphs) "✧" else "*", color = accent, style = style, maxLines = 1, softWrap = false)
        Box(Modifier.weight(1f).height(1.dp).background(rightLine))
        Text(if (glyphs) "◈" else "o", color = accent, style = style, maxLines = 1, softWrap = false)
        Box(Modifier.weight(1f).height(1.dp).background(leftLine))
        Text(if (glyphs) "✧" else "*", color = accent, style = style, maxLines = 1, softWrap = false)
        Box(Modifier.weight(1f).height(1.dp).background(rightLine))
        Text(if (glyphs) "┼" else "+", color = accent, style = style, maxLines = 1, softWrap = false)
    }
}

// Batch 415 (Aurora Borealis Fase 4, pembatas ramai): pola spesifikasi `◈═══❖═══✦═══❖═══◈...` dipersingkat jadi 9 glyph supaya muat di layar sempit;
// garis `═` diganti hairline gradasi (kit B394). Glyph yang sama dgn probe `AURORA_GLYPH_PROBE` (tak ada glyph baru = tak ada risiko tofu baru).
private val AURORA_DIVIDER_PATTERN = listOf("◈", "❖", "✦", "❖", "◈", "❖", "✦", "❖", "◈")

private fun auroraAsciiGlyph(glyph: String): String = when (glyph) {
    "◈" -> "o"
    "❖" -> "+"
    else -> "*"
}

/** Batch 415: pembatas ramai statis = pemisah antar-grup di layar utama (antara kelompok status/banner dan kelompok visualizer + kontrol). Selain tema HUD = tidak menggambar apa pun. */
@Composable
internal fun AuroraGlyphDivider(modifier: Modifier = Modifier) {
    val spec = LocalSkeuTokens.current.depth?.ornament
    if (spec == null || spec.kind != DepthOrnamentKind.HUD) return
    val glyphs = rememberAuroraGlyphsSupported()
    val (leftLine, rightLine) = rememberAuroraHairlines(spec)
    val accent = spec.ring.copy(alpha = spec.ringAlpha)
    val style = MaterialTheme.typography.labelSmall
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        AURORA_DIVIDER_PATTERN.forEachIndexed { index, glyph ->
            // Celah ganjil = gradasi naik ke glyph kanan, genap = turun dari glyph kiri: terang selalu mendekati `❖`.
            if (index > 0) Box(Modifier.weight(1f).height(1.dp).background(if (index % 2 == 1) leftLine else rightLine))
            Text(if (glyphs) glyph else auroraAsciiGlyph(glyph), color = accent, style = style, maxLines = 1, softWrap = false)
        }
    }
}

// Batch 417 (Aurora Borealis Fase 4, lencana sudut): `「 ✦ POLAR-DARK // v2.0 」` di sisi kanan judul layar Pengaturan (baris judul yang sudah ada = 0 dp tinggi
// tambahan, tanpa risiko meluap seperti B415). Teks memakai escape `\u002F` untuk "//" supaya tes penjaga yang membuang komentar `//` per baris tak ikut memotongnya.
// Probe tofu TERPISAH: `「 」` (kurung sudut CJK) tak ada di probe kit lama; bila hilang, pengganti ASCII `[ * ... ]`.
private val AURORA_BADGE_PROBE = listOf("「", "」", "✦")
private const val AURORA_BADGE_TEXT = "「 ✦ POLAR-DARK \u002F\u002F v2.0 」"
// Batch 472: bentuk pendek bila teks penuh tak muat (terpotong di HP pada fontScale besar).
private const val AURORA_BADGE_SHORT = "「 ✦ POLAR-DARK 」"
private const val AURORA_BADGE_SHORT_ASCII = "[ * POLAR-DARK ]"
private const val AURORA_BADGE_TEXT_ASCII = "[ * POLAR-DARK \u002F\u002F v2.0 ]"

@Composable
private fun rememberAuroraBadgeSupported(): Boolean = remember {
    val probe = android.graphics.Paint()
    AURORA_BADGE_PROBE.all { probe.hasGlyph(it) }
}

/** Batch 417: lencana sudut statis, rata kanan, 1 baris tanpa membungkus. Selain tema HUD = tidak menggambar apa pun (judul Pengaturan tak berubah). */
@Composable
internal fun AuroraGlyphBadge(modifier: Modifier = Modifier) {
    val spec = LocalSkeuTokens.current.depth?.ornament
    if (spec == null || spec.kind != DepthOrnamentKind.HUD) return
    val supported = rememberAuroraBadgeSupported()
    var short by remember { mutableStateOf(false) }
    val full = if (supported) AURORA_BADGE_TEXT else AURORA_BADGE_TEXT_ASCII
    val brief = if (supported) AURORA_BADGE_SHORT else AURORA_BADGE_SHORT_ASCII
    Text(
        if (short) brief else full,
        onTextLayout = { if (it.hasVisualOverflow) short = true },
        color = spec.ring.copy(alpha = spec.ringAlpha),
        style = MaterialTheme.typography.labelSmall,
        textAlign = TextAlign.End,
        maxLines = 1,
        softWrap = false,
        modifier = modifier
    )
}

/** Batch 421: nama dan keterangan 4 fase warna Aurora (urutan = `BorealPhaseAccents`: Emerald, Glacial Cyan, Cosmic Violet, Solar Magenta). */
private fun auroraPhaseNameRes(phase: Int): Int = when (phase.mod(BorealPhaseCycle.COUNT)) {
    0 -> R.string.aurora_phase_0_name
    1 -> R.string.aurora_phase_1_name
    2 -> R.string.aurora_phase_2_name
    else -> R.string.aurora_phase_3_name
}

private fun auroraPhaseDescRes(phase: Int): Int = when (phase.mod(BorealPhaseCycle.COUNT)) {
    0 -> R.string.aurora_phase_0_desc
    1 -> R.string.aurora_phase_1_desc
    2 -> R.string.aurora_phase_2_desc
    else -> R.string.aurora_phase_3_desc
}

// Batch 141: swipe lintas tab Mode Tab Horizontal TANPA pager. Jarak geser horizontal minimum
// (dp) supaya dihitung sebagai niat pindah tab — di bawah ini diabaikan (cegah pindah tab
// tak sengaja). Indeks tab terakhir = 3 (4 tab: Kontrol/Tampilan/Bantuan/Izin, sama dgn `tabLabels`).
private const val TAB_SWIPE_THRESHOLD_DP = 56
private const val HORIZONTAL_TAB_LAST_INDEX = 3

// Batch 362: id sheet kontrol tab Kontrol (disimpan lewat rememberSaveable; -1 = tertutup).
private const val CONTROL_SHEET_NONE = -1

// Batch 399: halaman tab Kontrol (disimpan lewat rememberSaveable): 0 = ubin navigasi (tab), 1 = Preset Cepat, 2 = Kontrol.
private const val KONTROL_PAGE_HUB = 0
private const val KONTROL_PAGE_PRESETS = 1
private const val KONTROL_PAGE_CONTROLS = 2

// Batch 400: halaman tab Tampilan (disimpan lewat rememberSaveable): 0 = ubin navigasi (tab), 1 = halaman Gaya Tampilan (grid ubin gaya + sheet).
private fun retroPresetDescRes(preset: RetroScreenPreset): Int = when (preset) {
    RetroScreenPreset.WALNUT -> R.string.retro_preset_walnut
    RetroScreenPreset.E_INK -> R.string.retro_preset_eink
    RetroScreenPreset.OLED -> R.string.retro_preset_oled
    RetroScreenPreset.SAGE -> R.string.retro_preset_sage
    RetroScreenPreset.AMBER -> R.string.retro_preset_amber
}

private const val TAMPILAN_PAGE_HUB = 0
private const val TAMPILAN_PAGE_STYLE = 1
private const val TAMPILAN_PAGE_AURORA = 2 // Batch 421: layar tujuan Fase warna Aurora (hanya tema Aurora Borealis)
private const val TAMPILAN_PAGE_WIDGET = 4 // Hub skin widget beranda (terpisah dari tema app)
private const val TAMPILAN_PAGE_RETRO = 3 // Layar tujuan Preset layar Retro (hanya tema Retro Hardware)

// Batch 401: halaman tab Bantuan (disimpan lewat rememberSaveable): 0 = ubin navigasi (tab), 1 = Izin baterai & autostart, 2 = Izin DUMP.
private const val BANTUAN_PAGE_HUB = 0
private const val BANTUAN_PAGE_BATTERY = 1
private const val BANTUAN_PAGE_DUMP = 2
private const val CONTROL_SHEET_BASS = 0
private const val CONTROL_SHEET_VIRT = 1
private const val CONTROL_SHEET_LOUD = 2
private const val CONTROL_SHEET_GAIN = 3
private const val CONTROL_SHEET_COMP = 4
private const val CONTROL_SHEET_VOCAL = 5
private const val CONTROL_SHEET_CLARITY = 6
private const val CONTROL_SHEET_EQ = 7

// Batch 365: gaya tampilan (urutan = urutan ubin; indeks = id sheet, -1 = tertutup). Batch 494: tema bawaan (Obsidian Tide) juga punya ubin.
private const val THEME_SHEET_NONE = -1

@Immutable
private class ThemeOption(val key: String, val titleRes: Int, val descRes: Int, val icon: ImageVector)

private val THEME_OPTIONS = listOf(
    ThemeOption(PrefsHelper.APP_THEME_AMOLED_GLASS, R.string.theme_style_glass_title, R.string.theme_style_glass_desc, Icons.Filled.Stars),
    ThemeOption(PrefsHelper.APP_THEME_RADICAL_SKEUO, R.string.theme_style_title, R.string.theme_style_desc, Icons.Filled.Settings),
    ThemeOption(PrefsHelper.APP_THEME_SKEUOMORPHISM, R.string.theme_style_skeuo_title, R.string.theme_style_skeuo_desc, Icons.Filled.Build),
    ThemeOption(PrefsHelper.APP_THEME_STUDIO_EQ, R.string.theme_style_studioeq_title, R.string.theme_style_studioeq_desc, Icons.Filled.Equalizer),
    ThemeOption(PrefsHelper.APP_THEME_SERENE_M3, R.string.theme_style_serene_title, R.string.theme_style_serene_desc, Icons.Filled.Spa),
    ThemeOption(PrefsHelper.APP_THEME_OLD_MONEY, R.string.theme_style_oldmoney_title, R.string.theme_style_oldmoney_desc, Icons.Filled.WorkspacePremium),
    ThemeOption(PrefsHelper.APP_THEME_SPACE, R.string.theme_style_space_title, R.string.theme_style_space_desc, Icons.Filled.Stars),
    ThemeOption(PrefsHelper.APP_THEME_RETRO_HARDWARE, R.string.theme_style_retro_title, R.string.theme_style_retro_desc, Icons.Filled.GraphicEq),
    ThemeOption(PrefsHelper.APP_THEME_AURORA_BOREALIS, R.string.theme_style_boreal_title, R.string.theme_style_boreal_desc, Icons.Filled.GraphicEq),
    ThemeOption(PrefsHelper.APP_THEME_SYNTHWAVE_NOIR, R.string.theme_style_synth_title, R.string.theme_style_synth_desc, Icons.Filled.Stars),
    ThemeOption(PrefsHelper.APP_THEME_SUBZERO_CARTOGRAPHY, R.string.theme_style_subzero_title, R.string.theme_style_subzero_desc, Icons.Filled.Explore)
)

// Batch 158: default `spectrumLevels` BoosterScreen — 1 instance dipakai ulang, bukan array baru per frame.
private val NO_SPECTRUM_LEVELS = FloatArray(AudioEnhancerService.SPECTRUM_BAND_COUNT)

// Batch 285: tinggi batang motif waveform header, dulu `listOf(...)` baru di tiap rekomposisi header.
private val HEADER_WAVE_HEIGHTS = listOf(0.4f, 0.7f, 1f, 0.55f, 0.85f, 0.35f, 0.65f, 0.45f)

// Batch 355 (audit anti-jank): kuas bar waveform header dibuat SEKALI (sebelumnya 8 objek `Brush` baru tiap rekomposisi layar utama); warnanya konstanta top-level.
private val HEADER_WAVE_BRUSH = Brush.verticalGradient(listOf(DynamicColorAccent2, DynamicColorAccent))

private val SUBZERO_WAVE_BRUSHES: List<Brush> = List(SUBZERO_TONE_COUNT) { Brush.verticalGradient(listOf(subzeroTone(it), subzeroTone(it).copy(alpha = 0.55f))) }

// Batch 141: murni (tanpa state/Compose) — +1 = tab berikutnya (geser ke KIRI), -1 = tab
// sebelumnya (geser ke KANAN), 0 = belum melewati ambang. Batas ujung (tab pertama/terakhir)
// ditangani pemanggil lewat `coerceIn`, tanpa wrap-around.
private fun tabSwipeDelta(totalDragPx: Float, thresholdPx: Float): Int = when {
    totalDragPx <= -thresholdPx -> 1
    totalDragPx >= thresholdPx -> -1
    else -> 0
}

/** Batch 377 (anti-jank): level preset yang SAMA PERSIS dengan nilai slider (`clarity.toInt()`), atau -1 bila tak ada. Dipakai sebagai parameter
 *  `Int` stabil untuk [ClarityPresetRow], sehingga baris chip hanya direkomposisi saat chip terpilih berubah, bukan tiap tick slider. */
private fun clarityPresetLevelOrNone(clarity: Float): Int {
    val level = clarity.toInt()
    return if (level == 0 ||
        level == ClarityCurve.PRESET_NATURAL ||
        level == ClarityCurve.PRESET_CRYSTAL ||
        level == ClarityCurve.PRESET_ULTRA
    ) level else -1
}

/** Batch 282: chip cepat di bawah slider Clarity (Mati / Natural / Crystal / Ultra Immersive). Murni pintasan nilai slider
 *  (`ClarityCurve.PRESET_*`): terpilih = nilai slider PERSIS sama dengan tangga itu; geser slider ke nilai lain = tak ada chip terpilih.
 *  Pola tampilan sama dengan pil Preset Cepat (`SkeuPresetPill` + FilterChip untuk tema tanpa kedalaman). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClarityPresetRow(selectedLevel: Int, onSelect: (Int) -> Unit) {
    val haptics = rememberAppHaptics()
    // Batch 377 (anti-jank): daftar label dibuat ulang hanya bila teksnya berubah (ganti bahasa), bukan tiap tick slider.
    val labelOff = stringResource(R.string.clarity_preset_off)
    val labelNatural = stringResource(R.string.clarity_preset_natural)
    val labelCrystal = stringResource(R.string.clarity_preset_crystal)
    val labelUltra = stringResource(R.string.clarity_preset_ultra)
    val tiers = remember(labelOff, labelNatural, labelCrystal, labelUltra) {
        listOf(
            labelOff to 0,
            labelNatural to ClarityCurve.PRESET_NATURAL,
            labelCrystal to ClarityCurve.PRESET_CRYSTAL,
            labelUltra to ClarityCurve.PRESET_ULTRA
        )
    }
    // Batch 360 (anti-scrolling): `FlowRow` menggantikan Row + horizontalScroll + bleedHorizontally (B289) — chip membungkus ke baris berikut.
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (LocalSkeuTokens.current.depth != null) Modifier.padding(vertical = 7.dp) else Modifier),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CompositionLocalProvider(LocalIndication provides NoRippleIndication) {
            tiers.forEach { (label, level) ->
                val selected = selectedLevel == level
                val pick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSelect(level)
                }
                SkeuPresetPill(selected = selected, onClick = pick, label = label) {
                    Box(modifier = Modifier.then(if (selected) Modifier.skeuGlow(LocalSkeuTokens.current.primaryGlow, spread = 8.dp) else Modifier)) {
                        FilterChip(
                            selected = selected,
                            onClick = pick,
                            label = { Text(label) },
                            shape = RoundedCornerShape(50),
                            border = if (selected) null else BorderStroke(1.dp, LocalSkeuTokens.current.mutedText.copy(alpha = 0.35f)),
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BoosterScreen(
    onBass: (Short) -> Unit,
    onVirtualizer: (Short) -> Unit,
    onLoudness: (Float) -> Unit,
    onEqualizerBand: (Int, Short) -> Unit = { _, _ -> },
    // Batch 121 (Fase 8 ROI #4 "Compressor"): pola parameter SAMA PERSIS onLoudness/
    // loudnessSupported/loudnessEffectState/initialLoudness di atas — kartu baru,
    // BUKAN pengganti effect lain manapun.
    onCompressor: (Int) -> Unit = {},
    // Batch 209: slider "Vocal Focus" (0..100) di bawah Compressor — keseimbangan vokal vs bass/treble.
    onVocalFocus: (Int) -> Unit = {},
    // Batch 282: slider Clarity (0..100) + chip cepat Natural/Crystal/Ultra Immersive — kejernihan & "udara" nada tinggi.
    onClarity: (Int) -> Unit = {},
    // Batch 340: slider Gain Keluaran (0..PrefsHelper.OUTPUT_GAIN_MAX_DB dB) — gain masuk kompresor/limiter, agar volume HP tak perlu mentok.
    onOutputGain: (Int) -> Unit = {},
    onOpenHelp: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    bassSupported: Boolean = true,
    virtualizerSupported: Boolean = true,
    loudnessSupported: Boolean = true,
    compressorSupported: Boolean = true,
    bassStrengthSupported: Boolean = true,
    virtualizerStrengthSupported: Boolean = true,
    // Batch 58: EffectState (Batch 57) di-poll ViewModel, dipass ke sini buat helpText
    // yang lebih spesifik (FAILED/CONTROL_LOST) — default ENABLED biar preview/pemanggil
    // lama yang belum kasih parameter ini tidak berubah perilaku (backward-compatible).
    bassEffectState: AudioEnhancerService.EffectState = AudioEnhancerService.EffectState.ENABLED,
    virtualizerEffectState: AudioEnhancerService.EffectState = AudioEnhancerService.EffectState.ENABLED,
    loudnessEffectState: AudioEnhancerService.EffectState = AudioEnhancerService.EffectState.ENABLED,
    compressorEffectState: AudioEnhancerService.EffectState = AudioEnhancerService.EffectState.ENABLED,
    // Batch 276: jangkauan slider Compressor/Vocal Focus (profil DynamicsProcessing cadangan, B264); default FULL = tanpa penanda.
    compressorReach: CompressorReach = CompressorReach.FULL,
    equalizerEffectState: AudioEnhancerService.EffectState = AudioEnhancerService.EffectState.ENABLED,
    // Batch 120 (Fase 8E, part 2/2 - lihat PROJECT_STATE.md): default UNAVAILABLE (bukan
    // ENABLED seperti 4 EffectState di atas) — pemanggil lama tanpa parameter ini WAJIB
    // jatuh ke kartu "minta izin", BUKAN diam-diam nganggap fitur aktif.
    visualizerEffectState: AudioEnhancerService.EffectState = AudioEnhancerService.EffectState.UNAVAILABLE,
    // Batch 158: provider (bukan nilai) — pemanggil meneruskan `{ viewModel.spectrumLevels }` supaya
    // state ~20x/detik itu dibaca di fase GAMBAR `SpectrumBars`, bukan di komposisi BoosterScreen.
    spectrumLevels: () -> FloatArray = { NO_SPECTRUM_LEVELS },
    onRecordAudioPermissionResult: () -> Unit = {},
    onSpectrumVisible: (Boolean) -> Unit = {}, // Batch 482: spektrum hanya dipoll selagi kartunya tampil
    equalizerSupported: Boolean = false,
    equalizerBandCount: Int = 0,
    equalizerLevelMin: Short = -1500,
    equalizerLevelMax: Short = 1500,
    equalizerCenterFreqsHz: List<Int> = emptyList(),
    equalizerInitialLevels: List<Short> = emptyList(),
    initialBass: Float = 500f,
    initialVirtualizer: Float = 500f,
    initialLoudness: Float = 0f,
    initialCompressorAmount: Float = 0f,
    initialVocalFocus: Float = 50f,
    initialClarity: Float = 0f,
    initialOutputGain: Float = 0f, // Batch 340
    initialActivePreset: String? = null,
    onActivePresetChange: (String?) -> Unit = {},
    notificationPermissionGranted: Boolean = true,
    onOpenNotificationSettings: () -> Unit = {},
    // Batch 171 (port konfigurasi baterai LagFix): status optimasi baterai vs pembatasan latar belakang
    // (DUA hal terpisah) + callback ke Activity (intent Settings tetap dibuat di MainActivity).
    batteryUnrestricted: Boolean = true,
    backgroundRestricted: Boolean = false,
    onRequestBatteryExemption: () -> Unit = {},
    onOpenAppInfo: () -> Unit = {},
    useDynamicColor: Boolean = false,
    onUseDynamicColorChange: (Boolean) -> Unit = {},
    // Batch 38: appThemeStyleKey ganti dari Boolean (themeStyleIsRadical, Batch 36)
    // jadi String langsung — mewadahi >2 varian tema (sekarang 3: Midnight Glass /
    // Aurora Glass / Skeuomorphism) tanpa perlu Boolean kedua yang gampang rancu.
    // Default `PrefsHelper.APP_THEME_AMOLED_GLASS` konsisten dengan `MainActivity.kt`.
    appThemeStyleKey: String = PrefsHelper.APP_THEME_AMOLED_GLASS,
    onThemeStyleChange: (String) -> Unit = {},
    // Batch 421: pilihan manual fase warna Aurora Borealis (bitmask `BorealPhaseMask`, fase aktif, ketuk = nyalakan/matikan fase).
    auroraPhaseMask: Int = BorealPhaseMask.ALL,
    auroraPhase: Int = 0,
    onAuroraPhaseToggle: (Int) -> Unit = {},
    connectionState: BoosterViewModel.ConnectionState = BoosterViewModel.ConnectionState.CONNECTED,
    onRetryConnection: () -> Unit = {},
    onRestartService: () -> Unit = {},
    // Batch 62: wrapper ke BoosterViewModel.retryControlAcquisition() — default `{ false }`
    // biar preview/pemanggil lama yang belum kasih parameter ini tetap backward-compatible
    // (pola sama seperti default EffectState.ENABLED di atas, Batch 58).
    onRetryControl: () -> Boolean = { false },
    requestedCustomPresetName: String? = null,
    onRequestedPresetConsumed: () -> Unit = {},
    // Fitur baru: in-app update (UpdateManager.kt) — lihat UpdateBanner di atas.
    updateInfo: UpdateManager.UpdateInfo? = null,
    updateDownloadProgress: Float? = null,
    updateInstalling: Boolean = false,
    hasDownloadedUpdate: Boolean = false,
    updateDownloadFailed: Boolean = false,
    onDownloadUpdate: () -> Unit = {},
    onReinstallUpdate: () -> Unit = {},
    onUpdateDownloadFailedShown: () -> Unit = {},
    // Fase 0 item #9: state "Output-changed" — lihat OutputRouteBanner di bawah.
    lastOutputRouteInfo: String? = null,
    outputRouteInfoDismissed: Boolean = false,
    onDismissOutputRouteInfo: () -> Unit = {}
) {
    // Batch 285 (Fase 3, review rekomposisi): daftar 9 preset bawaan dulu DIBANGUN ULANG di tiap rekomposisi layar utama
    // (9 objek Preset + list EQ, tiap geser slider). Kini dibangun sekali lewat remember; label tetap dari stringResource
    // (di luar remember karena @Composable) dan jadi kunci supaya ganti bahasa tetap membangun ulang. Isi/nilai preset TIDAK berubah.
    val presetLabelFlat = stringResource(R.string.preset_flat)
    val presetLabelBassHeavy = stringResource(R.string.preset_bass_heavy)
    val presetLabelVocalBoost = stringResource(R.string.preset_vocal_boost)
    val presetLabelTrebleBoost = stringResource(R.string.preset_treble_boost)
    val presetLabelGaming = stringResource(R.string.preset_gaming)
    val presetLabelCinema = stringResource(R.string.preset_cinema)
    val presetLabelEdm = stringResource(R.string.preset_edm)
    val presetLabelPodcast = stringResource(R.string.preset_podcast)
    val presetLabelAcoustic = stringResource(R.string.preset_acoustic)
    val presets = remember(
        presetLabelFlat,
        presetLabelBassHeavy,
        presetLabelVocalBoost,
        presetLabelTrebleBoost,
        presetLabelGaming,
        presetLabelCinema,
        presetLabelEdm,
        presetLabelPodcast,
        presetLabelAcoustic
    ) {
    listOf(
        // Batch 64: nilai 3 preset non-flat DINAIKKAN ("perkuat efek preset", user eksplisit) —
        // Flat SENGAJA TIDAK disentuh (definisinya memang netral/nol, menaikkan nilainya
        // kontradiksi sama namanya sendiri). Bass/Virtualizer tetap dalam batas kontrak
        // platform 0..1000 (Batch 60, per mille, BUKAN device-specific) — Bass Heavy sekarang
        // MAX (1000). Loudness tetap dalam batas slider UI 0..3000 mB (baris valueRange di
        // bawah, FeatureControl loudness) supaya thumb slider gak invalid. Karakter tiap preset
        // (dominasi bass/virtualizer/loudness masing-masing) dipertahankan, cuma intensitasnya
        // naik proporsional (+11–50% tergantung headroom yang tersisa ke batas platform).
        // Batch 160 (request user "lengkapi preset utama dengan konfigurasi preset equalizer manual yang
        // belum merata"): 4 preset lama SEKARANG juga punya eqBands (dulu KOSONG = reset flat) supaya
        // 9 preset built-in seragam. Bass/Virtualizer/Loudness lama TIDAK diubah; EQ searah karakter tiap
        // preset dan sengaja beda dari 5 preset use-case di bawah. Flat = nol eksplisit (hasil sama dgn
        // perilaku lama). Urutan [60Hz, 230Hz, 910Hz, 3600Hz, 14000Hz], maks ±800 mB.
        // Batch 161 — STANDAR HEADROOM preset built-in (tertulis di PROJECT_STATE.md "Keputusan sadar"):
        // (H1) tiap band eqBands |nilai| ≤ 800 mB; (H2) puncak boost EQ (max eqBands, minimal 0) + loudness
        // ≤ 1800 mB (batas kasar penjumlahan terburuk, BELUM diuji dengar; BassBoost tak ikut dihitung).
        // Cinema (loudness 1600→1200) & EDM (2000→1050) dipangkas tepat sampai batas; EQ/bass/virtualizer tetap.
        // Batch 263 (request user: "Setiap preset outputnya itu terlalu keras, tuning semua agar jadi sweet spot") — STANDAR LEVEL
        // menggantikan H2 (H1 tetap): model sandbox (K-weighting BS.1770 + varian respons speaker HP; BassBoost diasumsikan +9 dB maks
        // di <150 Hz, NOT VERIFIED) menunjukkan 8 preset B161-B262 +8..+19 dB di atas Flat (nominal), selisih antar preset 10 dB:
        // LoudnessEnhancer 600-1200 mB (= +6..+12 dB) ditumpuk EQ boost + BassBoost 1000. Standar baru (cek: docs/preset_loudness_check.py):
        // (L1) rata-rata kenaikan K-weighted & speaker vs Flat = 3,0 ±0,5 dB untuk semua preset non-Flat (volume tak melompat antar
        // preset), (L2) K-weighted ≤ 5,5 dB dan speaker ≥ 0,5 dB, (L3) loudness ≤ 500 mB, BassBoost ≤ 700 (bass platform MAX dulu), EQ 60 Hz ≤ +500.
        // Bentuk EQ dipertahankan: offset seragam -50..-150 mB (Vocal/Treble/Gaming/Cinema), loudness 0 (Podcast 1200→0 dll; EQ tak berubah),
        // Bass Heavy/EDM: BassBoost 1000→700 + EQ 60/230 Hz dipangkas. Virtualizer TIDAK diubah (bukan stage gain; efek level di vendor tertentu NOT VERIFIED).
        // Naik/turun level semua preset = slider Loudness (100 mB = +1 dB), bukan angka preset.
        Preset(
            presetLabelFlat, bass = 0f, virtualizer = 0f, loudness = 0f,
            eqBands = listOf(0, 0, 0, 0, 0)
        ),
        Preset( // Bass Heavy: low-end tebal (60/230Hz naik), mid netral, treble sedikit dijinakkan
            presetLabelBassHeavy, bass = 700f, virtualizer = 400f, loudness = 50f,
            eqBands = listOf(500, 300, 0, -100, 0)
        ),
        Preset( // Vocal Boost: rumble dipangkas, 910Hz/3.6kHz (badan+presence vokal) naik, sedikit udara
            presetLabelVocalBoost, bass = 300f, virtualizer = 750f, loudness = 0f,
            eqBands = listOf(-200, -50, 350, 450, 100)
        ),
        Preset( // Treble Boost: low-end dikurangi, hi-mid naik bertahap, 14kHz paling tinggi (detail/udara)
            presetLabelTrebleBoost, bass = 150f, virtualizer = 950f, loudness = 0f,
            eqBands = listOf(-250, -150, 100, 400, 750)
        ),
        // Batch 136 (merge dari sesi paralel, aslinya "Batch 128" cabang lain — request
        // eksplisit user "preset powerful sesuai spesialisasi nya masing-masing"): 5 preset
        // baru, tiap satu SATU use-case spesifik (beda dari 4 preset di atas yang fokus 1
        // karakter audio) — Bass/Virtualizer/Loudness DIRANCANG BARENG eqBands (bukan cuma
        // 1 knob didorong) supaya benar-benar "powerful" buat skenario itu. eqBands index =
        // [60Hz, 230Hz, 910Hz, 3600Hz, 14000Hz].
        Preset( // Gaming: deteksi arah (virtualizer MAX) + detail langkah kaki/tembakan (boost hi-mid/treble)
            presetLabelGaming, bass = 400f, virtualizer = 1000f, loudness = 0f,
            eqBands = listOf(-100, -300, -50, 550, 600)
        ),
        Preset( // Cinema: dialog jernih (boost 910Hz) + rumble low-end + surround virtualizer tinggi
            presetLabelCinema, bass = 550f, virtualizer = 900f, loudness = 0f,
            eqBands = listOf(150, -150, 500, 200, 0)
        ),
        Preset( // EDM: signature V-shape (sub+bass+treble naik, mid di-scoop), bass 700 (Batch 263; dulu platform MAX)
            presetLabelEdm, bass = 700f, virtualizer = 750f, loudness = 0f,
            eqBands = listOf(500, 200, -400, 200, 600)
        ),
        Preset( // Podcast: kejernihan bicara — bass/virtualizer diminimalkan, mid presence suara dinaikkan
            presetLabelPodcast, bass = 100f, virtualizer = 150f, loudness = 0f,
            eqBands = listOf(-350, -150, 600, 350, -250)
        ),
        Preset( // Acoustic: hangat & natural, semua parameter halus (bukan ekstrem kayak 5 preset lain)
            presetLabelAcoustic, bass = 300f, virtualizer = 400f, loudness = 100f,
            eqBands = listOf(150, 100, 250, 150, 50)
        )
    )
    }
    var bass by remember { mutableFloatStateOf(initialBass) }
    var virtualizer by remember { mutableFloatStateOf(initialVirtualizer) }
    var loudness by remember { mutableFloatStateOf(initialLoudness) }
    var compressorAmount by remember { mutableFloatStateOf(initialCompressorAmount) }
    var vocalFocus by remember { mutableFloatStateOf(initialVocalFocus) }
    var clarity by remember { mutableFloatStateOf(initialClarity) } // Batch 282
    var outputGain by remember { mutableFloatStateOf(initialOutputGain) } // Batch 340
    // Preset yang tersimpan direstore di sini — nilai slider di atas sudah otomatis benar
    // karena tiap terapkan preset juga menulis nilai numeriknya ke PrefsHelper (lihat applyPreset).
    var activePreset by remember { mutableStateOf(initialActivePreset) }
    val haptics = rememberAppHaptics()
    // Counter yang di-increment tiap preset diterapkan, dipakai buat maksa EqualizerSection
    // reset tampilannya ke flat (0) juga — supaya konsisten sama nama presetnya. Sebelumnya
    // preset cuma reset bass/virtualizer/loudness, equalizer manual dibiarkan di posisi lama.
    var eqResetCounter by remember { mutableIntStateOf(0) }
    // Batch 63 (roadmap Fase 0 #7, audit Gap #16): nilai EQ eksplisit yang HARUS
    // ditampilkan EqualizerSection setelah preset diterapkan (built-in → flat/nol, custom
    // baru → nilai tersimpan preset itu). `null` = jangan override, biarkan EqualizerSection
    // pakai `equalizerInitialLevels` (dari device/persisted) seperti biasa — kasus ini cuma
    // di initial mount SEBELUM preset apapun pernah diterapkan di sesi Compose ini.
    var eqOverrideLevels by remember { mutableStateOf<List<Short>?>(null) }

    val context = LocalContext.current
    var customPresets by remember { mutableStateOf(PrefsHelper.getCustomPresets(context)) }
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var presetNameInput by remember { mutableStateOf("") }
    var presetPendingDelete by remember { mutableStateOf<String?>(null) }
    // Feedback sukses eksplisit (simpan/hapus preset, hapus log crash) — sebelumnya cuma
    // haptic + dialog tertutup diam-diam, tidak ada konfirmasi visual sama sekali kalau
    // aksi itu benar-benar berhasil (Fase 3 roadmap: "loading/success/error state feedback").
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    fun showSnackbar(message: String) {
        coroutineScope.launch {
            // Batch 288: `showSnackbar` ANTRE (mutex) di belakang snackbar yang masih tampil (Short =
            // 4 dtk), sehingga konfirmasi ganti tema yang kedua/ketiga muncul belakangan walau tema
            // sudah berganti seketika. Tutup yang lama dulu: pesan terbaru langsung tampil.
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    fun applyCustomPreset(preset: PrefsHelper.CustomPreset) {
        bass = preset.bass; onBass(preset.bass.toInt().toShort())
        virtualizer = preset.virtualizer; onVirtualizer(preset.virtualizer.toInt().toShort())
        loudness = preset.loudness; onLoudness(preset.loudness)
        // Batch 63 (roadmap Fase 0 #7, audit Gap #16): preset custom SEKARANG bisa punya
        // eqBands (disimpan sejak batch ini) — kalau ADA, terapkan ke tiap band + paksa
        // EqualizerSection recompose lewat eqResetCounter (pola sama seperti applyPreset
        // built-in di bawah). Kalau KOSONG (preset lama, disimpan SEBELUM batch ini, TIDAK
        // punya data EQ sama sekali), EQ manual user SENGAJA TIDAK disentuh — perilaku asli
        // sebelum batch ini, supaya preset lama tidak tiba-tiba terasa "menghapus" EQ yang
        // sudah diatur user secara manual (preset itu memang tidak pernah tahu nilai EQ-nya).
        if (preset.eqBands.isNotEmpty() && equalizerBandCount > 0) {
            val levels = List(equalizerBandCount) { i -> preset.eqBands.getOrElse(i) { 0 }.toShort() }
            levels.forEachIndexed { band, level -> onEqualizerBand(band, level) }
            eqOverrideLevels = levels
            eqResetCounter++
        }
        activePreset = preset.name
        onActivePresetChange(preset.name)
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun applyPreset(preset: Preset) {
        bass = preset.bass; onBass(preset.bass.toInt().toShort())
        virtualizer = preset.virtualizer; onVirtualizer(preset.virtualizer.toInt().toShort())
        loudness = preset.loudness; onLoudness(preset.loudness)
        activePreset = preset.label
        onActivePresetChange(preset.label)
        // Batch 136 (merge dari sesi paralel, aslinya "Batch 128" cabang lain, dgn hotfix
        // "Batch 129" cabang itu sudah dibawa masuk): eqBands KOSONG (cadangan; sejak Batch 160 tak ada lagi preset built-in begini) =
        // reset flat (0), PERILAKU ASLI TIDAK BERUBAH. eqBands ADA (semua 9 preset built-in sejak Batch 160) =
        // terapkan nilainya, bukan flat. `.toShort()` WAJIB eksplisit di KEDUA cabang —
        // tanpanya cabang literal `0` infer `List<Int>` vs cabang lain `List<Short>`,
        // compile error (LUB `List<Comparable<*> & Number>`); root-cause asli & fix
        // sudah terverifikasi CI oleh sesi sumbernya sebelum di-merge ke sini.
        if (equalizerBandCount > 0) {
            val levels = if (preset.eqBands.isNotEmpty()) {
                List(equalizerBandCount) { i -> preset.eqBands.getOrElse(i) { 0 }.toShort() }
            } else {
                List(equalizerBandCount) { 0.toShort() }
            }
            levels.forEachIndexed { band, level -> onEqualizerBand(band, level) }
            eqOverrideLevels = levels
            eqResetCounter++
        }
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    // Preset custom yang diminta lewat App Shortcut (long-press ikon launcher). LaunchedEffect
    // dipakai (bukan langsung di body) supaya cuma jalan sekali per request, dan supaya
    // customPresets sempat ke-load duluan sebelum dicari — kalau presetnya udah kehapus di
    // antara shortcut dibuat & di-tap, ya didiamkan saja (gak ada preset buat diterapkan).
    LaunchedEffect(requestedCustomPresetName, customPresets) {
        if (requestedCustomPresetName != null) {
            customPresets.firstOrNull { it.name == requestedCustomPresetName }?.let { applyCustomPreset(it) }
            onRequestedPresetConsumed()
        }
    }

    // Sinkronkan dynamic shortcut sekali tiap layar ini kebuka — jaring pengaman kalau ada
    // preset yang sempat berubah di luar sesi Compose ini (jarang terjadi, tapi murah kok).
    LaunchedEffect(Unit) {
        ShortcutHelper.refreshCustomPresetShortcuts(context)
    }

    // Fitur baru: in-app update — snackbar sekali tiap unduhan gagal, lalu konsumsi
    // flag-nya via callback (pola sama seperti requestedCustomPresetName di atas)
    // supaya tidak nongol berulang tiap recomposition selagi flag masih true.
    LaunchedEffect(updateDownloadFailed) {
        if (updateDownloadFailed) {
            showSnackbar(context.getString(R.string.update_download_failed_message))
            onUpdateDownloadFailedShown()
        }
    }

    LaunchedEffect(updateInstalling) {
        if (updateInstalling) showSnackbar(context.getString(R.string.update_installing_snackbar))
    }

    // Batch 97: request eksplisit user — revert TOTAL layout utama dari horizontal (tab+
    // HorizontalPager, Batch 94-96) balik ke vertikal (1 scroll gabungan, struktur pra-
    // Batch 94) SEBAGAI DEFAULT. Mode horizontal TIDAK dihapus — isinya (TabRow+
    // HorizontalPager di bawah, 100% tidak diubah dari Batch 96) sekarang jadi opsi
    // custom opt-in lewat toggle baru "Mode Tab Horizontal" di SettingsScreen.kt
    // (PrefsHelper.getUseHorizontalTabLayout, default false = vertikal — user existing
    // otomatis balik ke vertikal tanpa migrasi apa pun). `TabPageContent(page)` di bawah
    // adalah ekstraksi 1:1 (0 baris logic diubah) dari `when(page)` yang SEBELUMNYA inline
    // langsung di dalam HorizontalPager — dijadikan fungsi lokal supaya bisa dipanggil
    // ulang dari 2 tempat (horizontal: per-halaman pager; vertikal: 3x berurutan flat)
    // tanpa duplikasi kode sama sekali.
    var useHorizontalLayout by remember { mutableStateOf(PrefsHelper.getUseHorizontalTabLayout(context)) }

    // Batch 141 (request user: swipe lintas tab): `selectedTabIndex` DIHOIST dari dalam
    // `if (useHorizontalLayout)` ke sini supaya bisa dibaca modifier gestur di Box induk.
    // Tetap `rememberSaveable` (tahan rotasi/rekonfigurasi, Android Vital Guard UI State).
    // Swipe = detektor horizontal-drag di Box induk, BUKAN pager: 0 re-layout, 0 pengukuran
    // tinggi, tetap 1 scrollport (lesson Batch 104-105: pager auto-height = regresi UI).
    // `latestOnSwipeTab` pakai `rememberUpdatedState` supaya blok `pointerInput(Unit)` TIDAK
    // restart tiap tab berubah (lesson Batch 138-140: key `value` = restart paksa di tengah gestur).
    // Batch 407 (pulihkan tab terakhir): nilai awal = tab terakhir yang tersimpan (peluncuran dingin); `rememberSaveable` tetap menang saat rotasi /
    // proses dipulihkan sistem. Halaman dalam tab (Kontrol/Tampilan/Bantuan/Izin) sengaja TIDAK dipulihkan: selalu mulai dari ubin navigasi.
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(PrefsHelper.getLastMainTab(context, HORIZONTAL_TAB_LAST_INDEX)) }
    LaunchedEffect(selectedTabIndex) {
        val tab = selectedTabIndex
        withContext(Dispatchers.IO) { PrefsHelper.setLastMainTab(context, tab) }
    }
    var controlSheet by rememberSaveable { mutableIntStateOf(CONTROL_SHEET_NONE) }
    var kontrolPage by rememberSaveable { mutableIntStateOf(KONTROL_PAGE_HUB) }
    // Batch 399: Kembali dari halaman Preset Cepat/Kontrol -> ubin navigasi (sheet kontrol menangani Kembali-nya sendiri lebih dulu).
    BackHandler(enabled = kontrolPage != KONTROL_PAGE_HUB) { kontrolPage = KONTROL_PAGE_HUB }
    // Batch 400: tab Tampilan = 2 ubin (Warna ikut wallpaper, Gaya Tampilan); grid gaya dipindah ke halaman penuh. Kembali -> ubin navigasi (sheet gaya menutup dulu).
    var tampilanPage by rememberSaveable { mutableIntStateOf(TAMPILAN_PAGE_HUB) }
    BackHandler(enabled = tampilanPage != TAMPILAN_PAGE_HUB) { tampilanPage = TAMPILAN_PAGE_HUB }
    // Batch 401: tab Bantuan = 3 ubin (Izin baterai & autostart, Izin DUMP, Penjelasan fitur); kartu lama dipindah ke halaman penuh. Kembali -> ubin navigasi.
    var bantuanPage by rememberSaveable { mutableIntStateOf(BANTUAN_PAGE_HUB) }
    BackHandler(enabled = bantuanPage != BANTUAN_PAGE_HUB) { bantuanPage = BANTUAN_PAGE_HUB }
    // Batch 402: tab Izin = 3 ubin (Izin inti / opsional / otomatis); isi lama dipindah ke halaman penuh per kelompok. Kembali -> ubin navigasi.
    var izinPage by rememberSaveable { mutableIntStateOf(IZIN_PAGE_HUB) }
    BackHandler(enabled = izinPage != IZIN_PAGE_HUB) { izinPage = IZIN_PAGE_HUB }
    // Batch 399: gulir layar utama MATI selama isi muat di layar (tab Kontrol = 2 ubin): tanpa gulir, tanpa efek regang ujung; aktif lagi bila isi lebih tinggi
    // dari layar (fontScale besar / layar pendek / tab lain). `maxValue` hanya berubah saat tata letak berubah, bukan tiap piksel gulir.
    val mainScrollState = rememberScrollState()
    var themeSheet by rememberSaveable { mutableIntStateOf(THEME_SHEET_NONE) }
    val onSwipeTab: (Int) -> Unit = { delta ->
        val target = (selectedTabIndex + delta).coerceIn(0, HORIZONTAL_TAB_LAST_INDEX)
        // Batch 400: halaman penuh (Kontrol/Gaya Tampilan) menggantikan layar utama: gestur geser tab tak boleh memindahkan tab di baliknya.
        if (target != selectedTabIndex && kontrolPage == KONTROL_PAGE_HUB && tampilanPage == TAMPILAN_PAGE_HUB && bantuanPage == BANTUAN_PAGE_HUB && izinPage == IZIN_PAGE_HUB) {
            selectedTabIndex = target
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    val latestOnSwipeTab by rememberUpdatedState(onSwipeTab)

    // Batch 399 (permintaan user: tab Kontrol TIDAK boleh gulir vertikal): isi lama tab Kontrol dibagi dua bagian dan dipindah ke halaman khusus;
    // tab sendiri kini hanya 2 ubin navigasi (`KontrolHub`). Kode bagian (chip preset + dialog; ubin kontrol + sheet) dipindah UTUH, 0 logika berubah.
    @Composable
    fun KontrolSections(showPresets: Boolean, showControls: Boolean) {
        if (showPresets) {
        Column {
            // Batch 293: +8dp di atas label — sebelumnya label hampir sama jauh ke bilah tab di atasnya dan ke chip yang
            // dilabelinya (screenshot v292), jadi kelompoknya ambigu. Batch 295: terukur di HP (v294) cuma ~33dp di atas vs
            // ~29dp di bawah (bayangan chip 7dp + leading teks ikut menambah jarak bawah) -> atas 16dp, Spacer bawah 8dp -> 4dp
            // (sasaran ~41dp vs ~25dp).
            Spacer(modifier = Modifier.height(4.dp))
            // Batch 360 (anti-scrolling): `FlowRow` menggantikan Row + horizontalScroll + bleedHorizontally (B289); chip
            // (bawaan + custom + "Simpan") membungkus ke baris berikut. Ruang vertikal utk bayangan pil timbul (B183) tetap
            // hanya di tema berkedalaman fisik (Old Money); tema lain 0 berubah.
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (LocalSkeuTokens.current.depth != null) Modifier.padding(vertical = 7.dp) else Modifier),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompositionLocalProvider(LocalIndication provides NoRippleIndication) {
                presets.forEach { preset ->
                    val selected = activePreset == preset.label
                    SkeuPresetPill(selected = selected, onClick = { applyPreset(preset) }, label = preset.label) {
                    Box(modifier = Modifier.then(if (selected) Modifier.skeuGlow(LocalSkeuTokens.current.primaryGlow, spread = 8.dp) else Modifier)) {
                        FilterChip(
                            selected = selected,
                            onClick = { applyPreset(preset) },
                            label = { Text(preset.label) },
                            shape = RoundedCornerShape(50),
                            // Batch 93 (roadmap.md Fase 7 Fase 2 opsi C, "styling pill Preset
                            // Cepat"): shape capsule SUDAH ada sejak awal (RoundedCornerShape(50)
                            // = fully rounded karena tinggi chip << lebar, TIDAK diubah — sesuai
                            // roadmap "TETAP horizontal-scroll", scope cuma selected-state). Yang
                            // diubah: unselected SEBELUMNYA filled abu-abu (`surfaceVariant`) —
                            // SEKARANG transparan + border tipis (`mutedText` alpha 0.35, token
                            // yang SUDAH ada di ke-4 varian, 0 token baru) ala iOS "outline-only".
                            // Selected TETAP filled solid `primary` + `skeuGlow` (SUDAH cukup
                            // tegas dari awal, tidak disentuh) — border sengaja `null` pas
                            // selected, nambah border DI ATAS fill+glow yang udah rame cuma bikin
                            // berantakan, bukan nambah ketegasan.
                            border = if (selected) null else BorderStroke(1.dp, LocalSkeuTokens.current.mutedText.copy(alpha = 0.35f)),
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
                customPresets.forEach { custom ->
                    val selected = activePreset == custom.name
                    SkeuPresetPill(
                        selected = selected,
                        onClick = { applyCustomPreset(custom) },
                        label = custom.name,
                        trailingIcon = {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_delete_preset, custom.name),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable(role = Role.Button) { presetPendingDelete = custom.name }
                                    .padding(16.dp)
                            )
                        }
                    ) {
                    Box(modifier = Modifier.then(if (selected) Modifier.skeuGlow(LocalSkeuTokens.current.primaryGlow, spread = 8.dp) else Modifier)) {
                        FilterChip(
                            selected = selected,
                            onClick = { applyCustomPreset(custom) },
                            label = { Text(custom.name) },
                            trailingIcon = {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_delete_preset, custom.name),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clickable(role = Role.Button) { presetPendingDelete = custom.name }
                                        .padding(16.dp)
                                )
                            },
                            shape = RoundedCornerShape(50),
                            // Batch 93: sinkron persis styling preset bawaan di atas — 0 alasan
                            // preset custom beda treatment dari preset bawaan.
                            border = if (selected) null else BorderStroke(1.dp, LocalSkeuTokens.current.mutedText.copy(alpha = 0.35f)),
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
                SkeuPresetPill(
                    selected = false,
                    onClick = { presetNameInput = ""; showSavePresetDialog = true },
                    label = stringResource(R.string.preset_save_chip),
                    leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    labelColor = MaterialTheme.colorScheme.onSurface
                ) {
                    AssistChip(
                        onClick = { presetNameInput = ""; showSavePresetDialog = true },
                        label = { Text(stringResource(R.string.preset_save_chip)) },
                        leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        shape = RoundedCornerShape(50)
                    )
                }
                }
            }
            // Batch 30: empty state — sebelumnya user baru yang belum pernah simpan preset
            // custom cuma lihat 4 chip bawaan + 1 chip "Simpan" tanpa konteks apapun (chip
            // "Simpan" doang gak menjelaskan APA yang disimpan/KAPAN berguna). Hint 1 baris
            // ini CUMA muncul kalau belum ada preset custom sama sekali — begitu user
            // nyimpen 1 preset pertama, hint otomatis hilang (gak numpuk jadi noise permanen).
            if (customPresets.isEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    stringResource(R.string.presets_empty_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalSkeuTokens.current.mutedText
                )
            }
        }

        if (showSavePresetDialog) {
            // Cegah nama custom preset sama persis (case-insensitive) dengan salah satu
            // dari 4 preset bawaan — tanpa ini, chip built-in & chip custom bisa
            // sama-sama ke-highlight "selected" bareng saat activePreset match nama itu,
            // state visual jadi ambigu meski fungsinya sendiri tetap benar.
            //
            // Batch 8: cek yang sama juga WAJIB diterapkan ke SESAMA preset custom lain
            // (bukan cuma built-in) — sebelumnya cuma dicek ke `presets` (built-in), jadi
            // "Rock" dan "rock" bisa lolos jadi 2 custom preset terpisah yang isinya beda
            // tapi labelnya nyaris identik (dynamic shortcut & chip jadi membingungkan).
            // `it.name != trimmedPresetName` sengaja dikecualikan supaya nyimpen ulang
            // preset custom dengan nama PERSIS SAMA (exact match) tetap diizinkan —
            // itu perilaku "timpa yang lama" yang memang disengaja di
            // PrefsHelper.addCustomPreset, bukan bug.
            val trimmedPresetName = presetNameInput.trim()
            val nameCollidesWithBuiltIn = presets.any { it.label.equals(trimmedPresetName, ignoreCase = true) } ||
                customPresets.any { it.name != trimmedPresetName && it.name.equals(trimmedPresetName, ignoreCase = true) }
            SkeuAlertDialog(
                onDismissRequest = { showSavePresetDialog = false },
                title = { Text(stringResource(R.string.preset_save_dialog_title)) },
                text = {
                    OutlinedTextField(
                        value = presetNameInput,
                        // Batch 26: batas 24 karakter — tanpa ini nama panjang bikin chip
                        // preset (FilterChip lebar scroll horizontal) jadi meluber/kepotong
                        // aneh & dynamic shortcut (ShortcutHelper, label ikon launcher) juga
                        // ke-truncate paksa oleh sistem tanpa peringatan ke user.
                        onValueChange = { if (it.length <= PRESET_NAME_MAX_LENGTH) presetNameInput = it },
                        singleLine = true,
                        // Batch 184: wadah kolom isian = lantai sumur gelap di tema berkedalaman fisik
                        // (default Material persis di tema lain).
                        colors = skeuFieldColors(),
                        label = { Text(stringResource(R.string.preset_save_dialog_hint)) },
                        isError = nameCollidesWithBuiltIn,
                        supportingText = {
                            if (nameCollidesWithBuiltIn) {
                                Text(
                                    stringResource(R.string.preset_save_name_collision_error),
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Text(
                                    stringResource(
                                        R.string.preset_save_char_count,
                                        presetNameInput.length,
                                        PRESET_NAME_MAX_LENGTH
                                    ),
                                    color = LocalSkeuTokens.current.mutedText
                                )
                            }
                        }
                    )
                },
                confirmButton = {
                    SkeuTextButton(
                        enabled = trimmedPresetName.isNotBlank() && !nameCollidesWithBuiltIn,
                        onClick = {
                            // Batch 63 (roadmap Fase 0 #7, audit Gap #16): snapshot EQ SAAT
                            // SIMPAN — dibaca dari PrefsHelper (per-band, `eq_band_$band`),
                            // BUKAN dari state internal EqualizerSection (private, tidak bisa
                            // diakses dari sini). PrefsHelper adalah SUMBER KEBENARAN nilai EQ
                            // saat ini karena tiap slider band digeser, Service.setEqualizerBand()
                            // langsung menulis ke situ (lihat AudioEnhancerService.kt) — jadi
                            // baca balik dari sana selalu dapat nilai TERKINI tanpa perlu
                            // plumbing/hoisting state Compose baru sama sekali.
                            val eqBands = if (equalizerBandCount > 0) {
                                (0 until equalizerBandCount).map { band ->
                                    PrefsHelper.getEqualizerBandLevel(context, band, 0)
                                }
                            } else emptyList()
                            val newPreset = PrefsHelper.CustomPreset(
                                trimmedPresetName, bass, virtualizer, loudness, eqBands
                            )
                            // Batch 284 (Fase 3 polish): tulis di Dispatchers.IO dan laporkan HASIL-nya — gagal simpan
                            // (mis. penyimpanan HP penuh) kini muncul sebagai snackbar, bukan "disimpan" palsu.
                            showSavePresetDialog = false
                            coroutineScope.launch {
                                val saved = withContext(Dispatchers.IO) {
                                    PrefsHelper.addCustomPreset(context, newPreset)
                                }
                                if (saved) {
                                    customPresets = PrefsHelper.getCustomPresets(context)
                                    ShortcutHelper.refreshCustomPresetShortcuts(context)
                                    activePreset = newPreset.name
                                    onActivePresetChange(newPreset.name)
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showSnackbar(context.getString(R.string.preset_saved_message, newPreset.name))
                                } else {
                                    showSnackbar(context.getString(R.string.preset_save_failed_message, newPreset.name))
                                }
                            }
                        }
                    ) { Text(stringResource(R.string.preset_save_confirm)) }
                },
                dismissButton = {
                    SkeuTextButton(onClick = { showSavePresetDialog = false }) {
                        Text(stringResource(R.string.preset_save_cancel))
                    }
                }
            )
        }

        presetPendingDelete?.let { nameToDelete ->
            SkeuAlertDialog(
                onDismissRequest = { presetPendingDelete = null },
                title = { Text(stringResource(R.string.preset_delete_dialog_title)) },
                text = { Text(stringResource(R.string.preset_delete_dialog_body, nameToDelete)) },
                confirmButton = {
                    SkeuTextButton(onClick = {
                        PrefsHelper.deleteCustomPreset(context, nameToDelete)
                        customPresets = PrefsHelper.getCustomPresets(context)
                        ShortcutHelper.refreshCustomPresetShortcuts(context)
                        if (activePreset == nameToDelete) { activePreset = null; onActivePresetChange(null) }
                        presetPendingDelete = null
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        showSnackbar(context.getString(R.string.preset_deleted_message, nameToDelete))
                    }) { Text(stringResource(R.string.preset_delete_confirm)) }
                },
                dismissButton = {
                    SkeuTextButton(onClick = { presetPendingDelete = null }) {
                        Text(stringResource(R.string.preset_delete_cancel))
                    }
                }
            )
        }
        }
        if (showControls) {
        // Batch 13: label section "Kontrol" — porting dari docs/preview/current.html,
        // sebelumnya kartu Bass/Virtualizer/Loudness langsung tampil tanpa header section.
        // Batch 293: +16dp di atas label (atas ~32dp vs bawah ~20dp), alasan sama dengan "Preset Cepat".

        // Batch 88 (rombak iOS look, Fase 1, hybrid — lihat komentar panjang
        // `SkeuGroupDivider` di SkeuomorphicComponents.kt): SEBELUMNYA Bass/Virtualizer/
        // Loudness 3 `SkeuCard` TERPISAH (wrapInCard=true default) — SEKARANG 1 `SkeuCard`
        // gabungan ala grouped-list iOS (Settings.app: 1 kotak, N baris, garis tipis
        // pemisah), pola `wrapInCard=false` yang SAMA PERSIS yang sudah dipakai
        // `EqualizerSection` buat band-band-nya. Warna/border/shadow kartu 100% dari
        // `SkeuCard` yang SAMA seperti sebelumnya (`LocalSkeuTokens.current` per varian
        // tema) — TIDAK ADA logic tema baru di sini, cuma jumlah `SkeuCard` yang
        // dipanggil (dari 3 jadi 1) yang berubah.
        // Batch 362 (anti-scrolling): kartu Kontrol (7 baris slider) dipecah jadi 8 ubin (7 kontrol + Equalizer); tiap ubin membuka
        // `ModalBottomSheet` berisi kontrol itu saja. Layar tab Kontrol kini fixed (Preset Cepat + 4 baris ubin). Isi kontrol
        // (FeatureControl/EqualizerSection) TIDAK berubah; hanya wadahnya. Sheet terbuka tersimpan lewat `controlSheet` (rememberSaveable).
        val bassLabel = "${(bass.toInt() + 5) / 10}%" // Batch 290: persen (nilai tersimpan tetap 0..1000)
        val virtualizerLabel = "${(virtualizer.toInt() + 5) / 10}%"
        val loudnessLabel = "${loudness.toInt()} mB"
        val outputGainLabel = if (outputGain.toInt() == 0) "0 dB" else "+${outputGain.toInt()} dB"
        val compressorLabel = "${compressorAmount.toInt()}%"
        val vocalFocusLabel = "${vocalFocus.toInt()}%"
        val clarityLabel = "${clarity.toInt()}%"
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlTileRow {
                ControlTile(stringResource(R.string.feature_bass_title), Icons.AutoMirrored.Filled.VolumeUp, BassAccent, bassLabel, bassSupported && bassStrengthSupported, Modifier.weight(1f).fillMaxHeight()) { controlSheet = CONTROL_SHEET_BASS }
                ControlTile(stringResource(R.string.feature_virtualizer_title), Icons.Filled.SurroundSound, VirtualizerAccent, virtualizerLabel, virtualizerSupported && virtualizerStrengthSupported, Modifier.weight(1f).fillMaxHeight()) { controlSheet = CONTROL_SHEET_VIRT }
            }
            ControlTileRow {
                ControlTile(stringResource(R.string.feature_loudness_title), Icons.Filled.Campaign, LoudnessAccent, loudnessLabel, loudnessSupported, Modifier.weight(1f).fillMaxHeight()) { controlSheet = CONTROL_SHEET_LOUD }
                ControlTile(stringResource(R.string.feature_output_gain_title), Icons.Filled.Equalizer, LoudnessAccent, outputGainLabel, compressorSupported, Modifier.weight(1f).fillMaxHeight()) { controlSheet = CONTROL_SHEET_GAIN }
            }
            ControlTileRow {
                ControlTile(stringResource(R.string.feature_compressor_title), Icons.Filled.Compress, CompressorAccent, compressorLabel, compressorSupported, Modifier.weight(1f).fillMaxHeight()) { controlSheet = CONTROL_SHEET_COMP }
                ControlTile(stringResource(R.string.feature_vocal_focus_title), Icons.Filled.RecordVoiceOver, CompressorAccent, vocalFocusLabel, compressorSupported, Modifier.weight(1f).fillMaxHeight()) { controlSheet = CONTROL_SHEET_VOCAL }
            }
            ControlTileRow {
                ControlTile(stringResource(R.string.feature_clarity_title), Icons.Filled.GraphicEq, CompressorAccent, clarityLabel, compressorSupported, Modifier.weight(1f).fillMaxHeight()) { controlSheet = CONTROL_SHEET_CLARITY }
                if (equalizerSupported && equalizerBandCount > 0) {
                    ControlTile(stringResource(R.string.eq_title), Icons.Filled.GraphicEq, MaterialTheme.colorScheme.primary, null, true, Modifier.weight(1f).fillMaxHeight()) { controlSheet = CONTROL_SHEET_EQ }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        val openControlSheet = controlSheet
        if (openControlSheet != CONTROL_SHEET_NONE) {
            SkeuBottomSheet(onDismissRequest = { controlSheet = CONTROL_SHEET_NONE }) {
                when (openControlSheet) {
                    CONTROL_SHEET_BASS -> SheetCard {
                        ObsidianArtBand(R.drawable.obs_art_bass)
                        FeatureControl(
                            title = stringResource(R.string.feature_bass_title),
                            icon = Icons.AutoMirrored.Filled.VolumeUp,
                            accentColor = BassAccent,
                            accentColor2 = BassAccent2,
                            helpText = when {
                                !bassSupported -> stringResource(R.string.feature_help_unsupported)
                                // Batch 58: CONTROL_LOST/FAILED (Batch 57) diprioritaskan di atas cek
                                // strength_unsupported — dua-duanya soal "effect ada tapi lagi
                                // bermasalah", bukan soal chipset gak punya fitur kontrol granular.
                                bassEffectState == AudioEnhancerService.EffectState.CONTROL_LOST ->
                                    stringResource(R.string.feature_help_control_lost)
                                bassEffectState == AudioEnhancerService.EffectState.FAILED ->
                                    stringResource(R.string.feature_help_failed)
                                !bassStrengthSupported -> stringResource(R.string.feature_help_strength_unsupported)
                                else -> stringResource(R.string.feature_bass_help_normal)
                            },
                            value = bass,
                            // Batch 290: tampil persen (0..1000 -> 0..100%) seperti Compressor/Vocal Focus/Clarity; nilai tersimpan,
                            // preset, dan efek TETAP 0..1000 (hanya teks). +5 = pembulatan, jaga nilai preset yang bukan kelipatan 10.
                            valueLabel = bassLabel,
                            onValueChange = { bass = it; onBass(it.toInt().toShort()); activePreset = null; onActivePresetChange(null) },
                            valueRange = 0f..1000f,
                            step = 50f,
                            enabled = bassSupported && bassStrengthSupported,
                            wrapInCard = false
                        )
                    }
                    CONTROL_SHEET_VIRT -> SheetCard {
                        FeatureControl(
                            title = stringResource(R.string.feature_virtualizer_title),
                            icon = Icons.Filled.SurroundSound,
                            accentColor = VirtualizerAccent,
                            accentColor2 = VirtualizerAccent2,
                            helpText = when {
                                !virtualizerSupported -> stringResource(R.string.feature_help_unsupported)
                                virtualizerEffectState == AudioEnhancerService.EffectState.CONTROL_LOST ->
                                    stringResource(R.string.feature_help_control_lost)
                                virtualizerEffectState == AudioEnhancerService.EffectState.FAILED ->
                                    stringResource(R.string.feature_help_failed)
                                !virtualizerStrengthSupported -> stringResource(R.string.feature_help_strength_unsupported)
                                else -> stringResource(R.string.feature_virtualizer_help_normal)
                            },
                            value = virtualizer,
                            valueLabel = virtualizerLabel,
                            onValueChange = { virtualizer = it; onVirtualizer(it.toInt().toShort()); activePreset = null; onActivePresetChange(null) },
                            valueRange = 0f..1000f,
                            step = 50f,
                            enabled = virtualizerSupported && virtualizerStrengthSupported,
                            wrapInCard = false
                        )
                    }
                    CONTROL_SHEET_LOUD -> SheetCard {
                        FeatureControl(
                            title = stringResource(R.string.feature_loudness_title),
                            icon = Icons.Filled.Campaign,
                            accentColor = LoudnessAccent,
                            accentColor2 = LoudnessAccent2,
                            helpText = when {
                                !loudnessSupported -> stringResource(R.string.feature_help_unsupported)
                                loudnessEffectState == AudioEnhancerService.EffectState.CONTROL_LOST ->
                                    stringResource(R.string.feature_help_control_lost)
                                loudnessEffectState == AudioEnhancerService.EffectState.FAILED ->
                                    stringResource(R.string.feature_help_failed)
                                else -> stringResource(R.string.feature_loudness_help_normal)
                            },
                            value = loudness,
                            valueLabel = loudnessLabel,
                            onValueChange = { loudness = it; onLoudness(it); activePreset = null; onActivePresetChange(null) },
                            valueRange = 0f..3000f,
                            step = 50f,
                            enabled = loudnessSupported,
                            wrapInCard = false
                        )
                    }
                    CONTROL_SHEET_GAIN -> SheetCard {
                        // Batch 340 (request user: "biar gak perlu slide volume device sampai mentok"): gain masuk tahap input DynamicsProcessing, sebelum
                        // kompresor dan limiter -1 dBFS (lihat `AudioEnhancerService.setOutputGain`). Seperti Compressor/Clarity: SENGAJA tidak ikut
                        // preset (nilai tersimpan terpisah di PrefsHelper); hidup di objek DynamicsProcessing, jadi ketersediaannya mengikuti `compressorSupported`.
                        FeatureControl(
                            title = stringResource(R.string.feature_output_gain_title),
                            icon = Icons.Filled.Equalizer,
                            accentColor = LoudnessAccent,
                            accentColor2 = LoudnessAccent2,
                            helpText = when {
                                !compressorSupported -> stringResource(R.string.feature_help_unsupported)
                                compressorEffectState == AudioEnhancerService.EffectState.CONTROL_LOST ->
                                    stringResource(R.string.feature_help_control_lost)
                                compressorEffectState == AudioEnhancerService.EffectState.FAILED ->
                                    stringResource(R.string.feature_help_failed)
                                else -> stringResource(R.string.feature_output_gain_help_normal)
                            },
                            value = outputGain,
                            valueLabel = outputGainLabel,
                            onValueChange = { outputGain = it; onOutputGain(it.toInt()) },
                            valueRange = 0f..PrefsHelper.OUTPUT_GAIN_MAX_DB.toFloat(),
                            step = 1f,
                            enabled = compressorSupported,
                            wrapInCard = false
                        )
                    }
                    CONTROL_SHEET_COMP -> SheetCard {
                        // Batch 121 (Fase 8 ROI #4 "Compressor"): SENGAJA TIDAK ikut preset
                        // built-in/custom (applyPreset()/applyCustomPreset() di atas TIDAK diubah)
                        // — kartu independen, pola sama seperti EqualizerSection band manual yang
                        // juga tidak ikut ter-reset preset ANGKA-nya sendiri (cuma dipaksa flat via
                        // eqOverrideLevels terpisah). Micro-batch/Tunnel Vision: menambah Compressor
                        // ke sistem preset butuh sentuh applyPreset()+applyCustomPreset()+struktur
                        // data Preset/CustomPreset — di luar scope batch ini.
                        FeatureControl(
                            title = stringResource(R.string.feature_compressor_title),
                            icon = Icons.Filled.Compress,
                            accentColor = CompressorAccent,
                            accentColor2 = CompressorAccent2,
                            helpText = when {
                                !compressorSupported -> stringResource(R.string.feature_help_unsupported)
                                compressorEffectState == AudioEnhancerService.EffectState.CONTROL_LOST ->
                                    stringResource(R.string.feature_help_control_lost)
                                compressorEffectState == AudioEnhancerService.EffectState.FAILED ->
                                    stringResource(R.string.feature_help_failed)
                                // Batch 276: device hanya menerima limiter -> slider ini tidak berefek (nilai tetap tersimpan).
                                compressorReach == CompressorReach.LIMITER_ONLY -> stringResource(R.string.feature_compressor_help_limiter_only)
                                else -> stringResource(R.string.feature_compressor_help_normal)
                            },
                            value = compressorAmount,
                            valueLabel = compressorLabel,
                            onValueChange = { compressorAmount = it; onCompressor(it.toInt()) },
                            valueRange = 0f..100f,
                            step = 5f,
                            enabled = compressorSupported,
                            wrapInCard = false
                        )
                    }
                    CONTROL_SHEET_VOCAL -> SheetCard {
                        // Batch 209 (request user): keseimbangan vokal vs bass/treble untuk Compressor B208. Sama
                        // seperti Compressor: SENGAJA tidak ikut preset (nilai tersimpan di PrefsHelper terpisah).
                        FeatureControl(
                            title = stringResource(R.string.feature_vocal_focus_title),
                            icon = Icons.Filled.RecordVoiceOver,
                            accentColor = CompressorAccent,
                            accentColor2 = CompressorAccent2,
                            helpText = when {
                                !compressorSupported -> stringResource(R.string.feature_help_unsupported)
                                compressorEffectState == AudioEnhancerService.EffectState.CONTROL_LOST ->
                                    stringResource(R.string.feature_help_control_lost)
                                compressorEffectState == AudioEnhancerService.EffectState.FAILED ->
                                    stringResource(R.string.feature_help_failed)
                                // Batch 276: tanpa MBC (limiter saja) Vocal Focus tidak berefek; didahulukan dari petunjuk "Compressor 0%".
                                compressorReach == CompressorReach.LIMITER_ONLY -> stringResource(R.string.feature_compressor_help_limiter_only)
                                // Batch 211: Vocal Focus hanya berefek saat Compressor > 0 (nilai tetap tersimpan) -> beri petunjuk eksplisit.
                                compressorAmount <= 0f -> stringResource(R.string.feature_vocal_focus_help_inactive)
                                // Batch 276: post-EQ presence ditolak device -> hanya penekanan bass/treble (MBC) yang bekerja.
                                compressorReach == CompressorReach.NO_PRESENCE -> stringResource(R.string.feature_vocal_focus_help_no_presence)
                                else -> stringResource(R.string.feature_vocal_focus_help_normal)
                            },
                            value = vocalFocus,
                            valueLabel = vocalFocusLabel,
                            onValueChange = { vocalFocus = it; onVocalFocus(it.toInt()) },
                            valueRange = 0f..100f,
                            step = 5f,
                            enabled = compressorSupported,
                            wrapInCard = false
                        )
                    }
                    CONTROL_SHEET_CLARITY -> SheetCard {
                        // Batch 282 (request user: slider/preset khusus Clarity, "ultra immersive"): kejernihan + udara nada tinggi lewat tahap post-EQ
                        // DynamicsProcessing (lihat `ClarityCurve`). Sama seperti Compressor/Vocal Focus: SENGAJA tidak ikut preset built-in/custom
                        // (nilai tersimpan terpisah di PrefsHelper) dan tidak butuh Compressor menyala.
                        FeatureControl(
                            title = stringResource(R.string.feature_clarity_title),
                            icon = Icons.Filled.GraphicEq,
                            accentColor = CompressorAccent,
                            accentColor2 = CompressorAccent2,
                            helpText = when {
                                !compressorSupported -> stringResource(R.string.feature_help_unsupported)
                                compressorEffectState == AudioEnhancerService.EffectState.CONTROL_LOST ->
                                    stringResource(R.string.feature_help_control_lost)
                                compressorEffectState == AudioEnhancerService.EffectState.FAILED ->
                                    stringResource(R.string.feature_help_failed)
                                // Clarity memakai tahap post-EQ: profil cadangan tanpa post-EQ (NO_PRESENCE) atau tanpa MBC (LIMITER_ONLY) = tak berefek.
                                compressorReach != CompressorReach.FULL -> stringResource(R.string.feature_clarity_help_no_posteq)
                                else -> stringResource(R.string.feature_clarity_help_normal)
                            },
                            value = clarity,
                            valueLabel = clarityLabel,
                            onValueChange = { clarity = it; onClarity(it.toInt()) },
                            valueRange = 0f..100f,
                            step = 5f,
                            enabled = compressorSupported,
                            wrapInCard = false
                        )
                        if (compressorSupported && compressorReach == CompressorReach.FULL) {
                            Spacer(modifier = Modifier.height(8.dp))
                            ClarityPresetRow(selectedLevel = clarityPresetLevelOrNone(clarity), onSelect = { level -> clarity = level.toFloat(); onClarity(level) })
                        }
                    }
                    CONTROL_SHEET_EQ -> {
                        if (equalizerSupported && equalizerBandCount > 0) {
                            // Batch 362: nilai band TERKINI dibaca dari PrefsHelper (sumber kebenaran, ditulis tiap band digeser) — EqualizerSection ikut
                            // dibuang dari komposisi saat sheet ditutup, jadi tanpa ini buka-ulang menampilkan nilai awal usang. Kunci = reset preset.
                            val eqLevelsNow = remember(eqResetCounter, equalizerBandCount) {
                                val base = eqOverrideLevels ?: equalizerInitialLevels
                                List(equalizerBandCount) { band ->
                                    PrefsHelper.getEqualizerBandLevel(context, band, base.getOrElse(band) { 0 }.toInt()).toShort()
                                }
                            }
                            EqualizerSection(
                                // Batch 190: parameter list/angka dibungkus `EqualizerBands` (@Immutable, equals berdasar isi) —
                                // `List<...>` mentah dianggap TIDAK stabil oleh compiler Compose → kartu EQ (kurva + semua
                                // slider band) ikut rekomposisi tiap state lain di tab ini berubah (mis. drag Bass/Virtualizer).
                                bands = EqualizerBands(
                                    count = equalizerBandCount,
                                    levelMin = equalizerLevelMin,
                                    levelMax = equalizerLevelMax,
                                    centerFreqsHz = equalizerCenterFreqsHz,
                                    initialLevels = eqLevelsNow
                                ),
                                resetKey = eqResetCounter,
                                startExpanded = true,
                                // Batch 59: surface equalizerEffectState (Batch 57/58) ke sini — sisa
                                // item yang dicatat eksplisit di PROJECT_STATE.md Batch 58 ("belum
                                // disurface ke EqualizerSection, struktur multi-band beda dari
                                // FeatureControl tunggal"). Dipakai buat subtitle warning, BUKAN
                                // redesign kartu (pola sama seperti helpText Bass/Virtualizer/Loudness
                                // di atas, tapi effect state di sini cuma 1 nilai buat SEMUA band
                                // sekaligus — bukan per-band — karena Equalizer(0,0) di service adalah
                                // 1 objek AudioEffect tunggal, bukan N objek per band).
                                effectState = equalizerEffectState,
                                onBandChange = { band, level ->
                                    onEqualizerBand(band, level)
                                    activePreset = null; onActivePresetChange(null)
                                }
                            )
                        }
                    }
                    else -> Unit
                }
            }
        }
        }
    }

    @Composable
    fun KontrolHub() {
        val presetCount = presets.size + customPresets.size
        val currentPreset = activePreset
        val presetSubtitle = if (currentPreset != null) {
            stringResource(R.string.kontrol_nav_presets_active, currentPreset)
        } else {
            pluralStringResource(R.plurals.kontrol_nav_presets_count, presetCount, presetCount)
        }
        val controlsSubtitle = stringResource(
            R.string.kontrol_nav_controls_summary,
            "${(bass.toInt() + 5) / 10}%",
            "${(virtualizer.toInt() + 5) / 10}%"
        )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            KontrolNavTile(stringResource(R.string.presets_title), presetSubtitle, Icons.Filled.Tune, MaterialTheme.colorScheme.primary) {
                kontrolPage = KONTROL_PAGE_PRESETS
            }
            KontrolNavTile(stringResource(R.string.controls_title), controlsSubtitle, Icons.Filled.Equalizer, VirtualizerAccent) {
                kontrolPage = KONTROL_PAGE_CONTROLS
            }
        }
    }

    @Composable
    fun KontrolDestination() {
        val page = kontrolPage
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeuIconButton(onClick = { kontrolPage = KONTROL_PAGE_HUB }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Text(
                stringResource(if (page == KONTROL_PAGE_PRESETS) R.string.presets_title else R.string.controls_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        KontrolSections(showPresets = page == KONTROL_PAGE_PRESETS, showControls = page == KONTROL_PAGE_CONTROLS)
    }


    @Composable
    fun TampilanHub() {
        // Batch 416 (video HP: ubin kebesaran, kepotong, layar jadi bisa digulir): ubin varian padat + jarak 6 dp seperti tab Bantuan/Izin. Ubin sakelar
        // dulu membungkus judul 2 baris + deskripsi 4 baris (±142 dp); varian padat (judul 14 sp, padding 8 dp) memadatkannya ke ±85 dp.
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val stateText = stringResource(if (useDynamicColor) R.string.tampilan_toggle_on else R.string.tampilan_toggle_off)
                KontrolNavTile(
                    stringResource(R.string.dynamic_color_title),
                    stringResource(R.string.dynamic_color_desc),
                    Icons.Filled.Palette,
                    MaterialTheme.colorScheme.primary,
                    stateText = stateText,
                    trailing = { SkeuSwitch(checked = useDynamicColor, onCheckedChange = null) },
                    compact = true
                ) {
                    val on = !useDynamicColor
                    onUseDynamicColorChange(on)
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    showSnackbar(context.getString(if (on) R.string.dynamic_color_on_message else R.string.dynamic_color_off_message))
                }
            }
            val activeOption = THEME_OPTIONS.firstOrNull { it.key == appThemeStyleKey }
            KontrolNavTile(
                stringResource(R.string.tampilan_style_title),
                if (activeOption != null) {
                    stringResource(R.string.tampilan_nav_style_active, stringResource(activeOption.titleRes))
                } else {
                    stringResource(R.string.tampilan_nav_style_default)
                },
                activeOption?.icon ?: Icons.Filled.Palette,
                MaterialTheme.colorScheme.primary,
                compact = true
            ) {
                tampilanPage = TAMPILAN_PAGE_STYLE
            }
            KontrolNavTile(
                stringResource(R.string.widget_skin_title),
                stringResource(R.string.tampilan_nav_style_active, WidgetSkin.fromKey(PrefsHelper.getWidgetSkin(context)).label),
                Icons.Filled.Widgets,
                MaterialTheme.colorScheme.primary,
                compact = true
            ) {
                tampilanPage = TAMPILAN_PAGE_WIDGET
            }
            // Batch 421: ubin khusus tema Aurora Borealis untuk mengunci/memilih fase warna (ubin padat ke-3: tinggi hub tetap di bawah tab Izin 4 ubin).
            if (appThemeStyleKey == PrefsHelper.APP_THEME_AURORA_BOREALIS) {
                val phaseCount = BorealPhaseMask.count(auroraPhaseMask)
                KontrolNavTile(
                    stringResource(R.string.aurora_phase_title),
                    when (phaseCount) {
                        1 -> stringResource(R.string.aurora_phase_nav_locked, stringResource(auroraPhaseNameRes(BorealPhaseMask.first(auroraPhaseMask))))
                        BorealPhaseCycle.COUNT -> stringResource(R.string.aurora_phase_nav_all)
                        else -> pluralStringResource(R.plurals.aurora_phase_nav_multi, phaseCount, phaseCount)
                    },
                    Icons.Filled.Palette,
                    borealPhaseAccent(auroraPhase),
                    compact = true
                ) {
                    tampilanPage = TAMPILAN_PAGE_AURORA
                }
            }
            if (appThemeStyleKey == PrefsHelper.APP_THEME_RETRO_HARDWARE) {
                KontrolNavTile(
                    stringResource(R.string.retro_preset_title),
                    RetroScreen.preset.label,
                    Icons.Filled.Palette,
                    RetroScreen.preset.ink,
                    compact = true
                ) {
                    tampilanPage = TAMPILAN_PAGE_RETRO
                }
            }
        }
    }

    @Composable
    fun WidgetSkinDestination() {
        var current by remember { mutableStateOf(WidgetSkin.fromKey(PrefsHelper.getWidgetSkin(context))) }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeuIconButton(onClick = { tampilanPage = TAMPILAN_PAGE_HUB }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Text(
                stringResource(R.string.widget_skin_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Text(stringResource(R.string.widget_skin_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        listOf(false to R.string.tampilan_toggle_off, true to R.string.tampilan_toggle_on).forEach { (running, label) ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                WidgetSkinPreview(current, running, "${current.label}, ${stringResource(label)}")
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            WidgetSkin.entries.chunked(2).forEach { pair ->
                ControlTileRow {
                    pair.forEach { skin ->
                        ControlTile(
                            skin.label,
                            Icons.Filled.Widgets,
                            colorResource(skin.accent),
                            null,
                            true,
                            Modifier.weight(1f).fillMaxHeight(),
                            selected = skin == current
                        ) {
                            current = skin
                            PrefsHelper.setWidgetSkin(context, skin.key)
                            BoosterWidgetProvider.refreshAll(context)
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun AuroraPhaseDestination() {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeuIconButton(onClick = { tampilanPage = TAMPILAN_PAGE_HUB }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Text(
                stringResource(R.string.aurora_phase_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Text(stringResource(R.string.aurora_phase_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(BorealPhaseCycle.COUNT) { phase ->
                val on = BorealPhaseMask.contains(auroraPhaseMask, phase)
                KontrolNavTile(
                    stringResource(auroraPhaseNameRes(phase)),
                    stringResource(auroraPhaseDescRes(phase)),
                    Icons.Filled.Palette,
                    borealPhaseAccent(phase),
                    stateText = stringResource(if (on) R.string.tampilan_toggle_on else R.string.tampilan_toggle_off),
                    trailing = { SkeuSwitch(checked = on, onCheckedChange = null) },
                    compact = true
                ) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onAuroraPhaseToggle(phase)
                }
            }
        }
    }

    @Composable
    fun RetroPresetDestination() {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeuIconButton(onClick = { tampilanPage = TAMPILAN_PAGE_HUB }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Text(
                stringResource(R.string.retro_preset_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Text(stringResource(R.string.retro_preset_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            RetroScreenPreset.entries.forEach { preset ->
                RetroPresetCard(
                    preset = preset,
                    selected = preset == RetroScreen.preset,
                    description = stringResource(retroPresetDescRes(preset)),
                    selectedLabel = stringResource(R.string.tampilan_toggle_on)
                ) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    RetroScreen.select(context, preset)
                }
            }
        }
    }

    @Composable
    fun TampilanDestination() {
        if (tampilanPage == TAMPILAN_PAGE_WIDGET) {
            WidgetSkinDestination()
            return
        }
        if (tampilanPage == TAMPILAN_PAGE_RETRO) {
            RetroPresetDestination()
            return
        }
        // Batch 421 (perbaikan CI run 217): cabang layar Fase warna Aurora di SINI, bukan di rantai `else if` utama, supaya urutan rantai halaman (dijaga tes) tak berubah.
        if (tampilanPage == TAMPILAN_PAGE_AURORA) {
            AuroraPhaseDestination()
            return
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeuIconButton(onClick = { tampilanPage = TAMPILAN_PAGE_HUB }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Text(
                stringResource(R.string.tampilan_style_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        // Batch 365 (anti-scrolling + tampilan premium): 6 kartu toggle gaya (satu scroll panjang) -> grid 2 kolom ubin gaya; ubin aktif = cekung
        // berbingkai aksen + centang. Ketuk ubin -> `ModalBottomSheet` berisi baris toggle PERSIS lama (judul, deskripsi, `SkeuSwitch`); logika
        // tetap: `appThemeStyleKey` = 1 nilai String (pilihan saling eksklusif), toggle ON = pilih gaya itu, OFF = kembali ke Midnight Glass
        // (APP_THEME_AMOLED_GLASS). Sheet ditutup setelah toggle supaya snackbar terlihat. Data gaya = `THEME_OPTIONS` (konstanta top-level).
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Batch 390: jumlah gaya kini 7 (ganjil) -> baris terakhir diisi `Spacer` agar ubin tetap 1/2 lebar (dulu `size / 2` membuang gaya ke-7).
            repeat((THEME_OPTIONS.size + 1) / 2) { row ->
                ControlTileRow {
                    for (col in 0..1) {
                        val index = row * 2 + col
                        if (index < THEME_OPTIONS.size) {
                            val option = THEME_OPTIONS[index]
                            ControlTile(
                                stringResource(option.titleRes),
                                option.icon,
                                MaterialTheme.colorScheme.primary,
                                null,
                                true,
                                Modifier.weight(1f).fillMaxHeight(),
                                selected = appThemeStyleKey == option.key
                            ) { themeSheet = index }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        val openThemeSheet = themeSheet
        if (openThemeSheet in THEME_OPTIONS.indices) {
            val option = THEME_OPTIONS[openThemeSheet]
            SkeuBottomSheet(onDismissRequest = { themeSheet = THEME_SHEET_NONE }) {
                SheetCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = appThemeStyleKey == option.key,
                                // Tema bawaan yang sedang aktif tak bisa "dimatikan" (tak ada tujuan lain).
                                enabled = !(option.key == PrefsHelper.APP_THEME_AMOLED_GLASS && appThemeStyleKey == option.key),
                                onValueChange = { isOn ->
                                    onThemeStyleChange(if (isOn) option.key else PrefsHelper.APP_THEME_AMOLED_GLASS)
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showSnackbar(
                                        if (isOn) {
                                            context.getString(R.string.theme_style_applied_message, context.getString(option.titleRes))
                                        } else {
                                            context.getString(R.string.theme_style_default_message)
                                        }
                                    )
                                    themeSheet = THEME_SHEET_NONE
                                },
                                role = Role.Switch
                            ),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(option.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                            Text(stringResource(option.titleRes), fontWeight = FontWeight.Bold)
                            Text(
                                stringResource(option.descRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalSkeuTokens.current.mutedText
                            )
                        }
                        SkeuSwitch(checked = appThemeStyleKey == option.key, onCheckedChange = null)
                    }
                }
            }
        }
    }

    @Composable
    fun BantuanHub() {
        val batterySummary = stringResource(
            when {
                backgroundRestricted -> R.string.bantuan_battery_restricted
                batteryUnrestricted -> R.string.battery_status_unrestricted
                else -> R.string.bantuan_battery_limited
            }
        )
        // Batch 402: ubin varian padat + jarak 6 dp: 3 ubin muat di sisa layar (di bawah header/visualizer/tab) tanpa terpotong dan tanpa gulir.
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            KontrolNavTile(
                stringResource(R.string.bantuan_battery_title),
                batterySummary,
                Icons.Filled.Shield,
                MaterialTheme.colorScheme.primary,
                compact = true
            ) {
                bantuanPage = BANTUAN_PAGE_BATTERY
            }
            KontrolNavTile(
                stringResource(R.string.bantuan_dump_title),
                stringResource(R.string.bantuan_dump_summary),
                Icons.Filled.GraphicEq,
                VirtualizerAccent,
                compact = true
            ) {
                bantuanPage = BANTUAN_PAGE_DUMP
            }
            // Batch 95: panah = ikon vektor (bukan karakter Unicode); kini ubin ber-panah-ke-kanan seperti ubin navigasi lain.
            KontrolNavTile(
                stringResource(R.string.see_full_explanation),
                stringResource(R.string.bantuan_help_summary),
                Icons.AutoMirrored.Filled.HelpOutline,
                MaterialTheme.colorScheme.primary,
                compact = true,
                onClick = onOpenHelp
            )
        }
    }

    @Composable
    fun BantuanDestination() {
        val page = bantuanPage
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeuIconButton(onClick = { bantuanPage = BANTUAN_PAGE_HUB }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Text(
                stringResource(if (page == BANTUAN_PAGE_BATTERY) R.string.bantuan_battery_title else R.string.bantuan_dump_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (page == BANTUAN_PAGE_BATTERY) {
        SkeuCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Text(stringResource(R.string.battery_card_title), fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    stringResource(R.string.battery_card_body),
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(10.dp))
                SkeuOutlinedButton(onClick = { OemAutostartHelper.openAutostartSettings(context) }) {
                    Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (OemAutostartHelper.deviceLikelyNeedsAutostart())
                            stringResource(R.string.battery_autostart_button)
                        else
                            stringResource(R.string.battery_autostart_button_generic)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                // Batch 171 (port LagFix): baris konfirmasi menggantikan tombol begitu user mengizinkan
                // (bukan lenyap tanpa jejak). Status dibaca ulang tiap onResume di MainActivity.
                if (batteryUnrestricted) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(stringResource(R.string.battery_status_unrestricted), style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    Text(stringResource(R.string.battery_status_limited), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    SkeuOutlinedButton(onClick = onRequestBatteryExemption) {
                        Text(stringResource(R.string.battery_status_allow_button))
                    }
                }
                // Pembatasan latar belakang dicek TERPISAH supaya centang di atas tak jadi sinyal aman palsu.
                if (backgroundRestricted) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        stringResource(R.string.battery_restricted_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SkeuOutlinedButton(onClick = onOpenAppInfo) {
                        Text(stringResource(R.string.battery_restricted_button))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(stringResource(R.string.battery_recents_note), style = MaterialTheme.typography.bodySmall)
            }
        }
        } else {
            // Batch 271: kartu mandiri izin DUMP (Shizuku) — lihat `DumpAccessCard`.
            DumpAccessCard()
        }
    }

    @Composable
    fun TabPageContent(page: Int) {
        when (page) {
        0 -> {
            KontrolHub()
        }

        1 -> {
            TampilanHub()
        }

        2 -> {
            BantuanHub()
        }
        // Batch 354 (request user): tab dashboard pemantau perizinan (hanya baca + pintasan; lihat PermissionDashboard.kt).
        3 -> {
        PermissionDashboardTab(
            notificationGranted = notificationPermissionGranted,
            batteryUnrestricted = batteryUnrestricted,
            backgroundRestricted = backgroundRestricted,
            onOpenNotificationSettings = onOpenNotificationSettings,
            onRequestBatteryExemption = onRequestBatteryExemption,
            onOpenAppInfo = onOpenAppInfo,
            onRecordAudioResult = onRecordAudioPermissionResult,
            page = IZIN_PAGE_HUB,
            onOpenPage = { izinPage = it }
        )
        }
        }
    }

    // Batch 402: halaman penuh tab Izin (kembali + judul kelompok + isi kelompok, dipindah UTUH dari tab lama).
    @Composable
    fun IzinDestination() {
        val page = izinPage
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeuIconButton(onClick = { izinPage = IZIN_PAGE_HUB }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Text(
                stringResource(
                    when (page) {
                        IZIN_PAGE_CORE -> R.string.perm_dash_group_core
                        IZIN_PAGE_OPTIONAL -> R.string.perm_dash_group_optional
                        IZIN_PAGE_ENGINE -> R.string.perm_dash_group_engine
                        else -> R.string.perm_dash_group_auto
                    }
                ),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        PermissionDashboardTab(
            notificationGranted = notificationPermissionGranted,
            batteryUnrestricted = batteryUnrestricted,
            backgroundRestricted = backgroundRestricted,
            onOpenNotificationSettings = onOpenNotificationSettings,
            onRequestBatteryExemption = onRequestBatteryExemption,
            onOpenAppInfo = onOpenAppInfo,
            onRecordAudioResult = onRecordAudioPermissionResult,
            page = page,
            onOpenPage = { izinPage = it }
        )
    }

    // Di layar lebar (tablet/foldable), konten dibatasi max 600dp dan ditengahkan supaya
    // slider/kartu tidak melebar aneh sampai ke tepi — di HP biasa (layar < 600dp) perilakunya
    // tetap sama seperti sebelumnya (full width).
    // Akar = tuan rumah lembar bawah (digambar di jendela utama).
    SkeuSheetHost {
        // Batch 141: detektor swipe-antar-tab dipasang di Box induk (bukan di Column ber-scroll)
        // supaya area geser = seluruh layar, bukan cuma setinggi konten tab. Dipasang KONDISIONAL
        // via `.then(...)`: mode vertikal (default) rantai modifier-nya identik dgn sebelum
        // Batch 141 (0 perubahan perilaku). Pass default (Main, anak→induk): Slider, kurva EQ,
        // Slider & verticalScroll sudah meng-consume gesture
        // mereka SEBELUM sampai sini → swipe di atas kontrol itu TIDAK pindah tab, tidak ada
        // konflik. Down/tap TIDAK di-consume (klik Tab/tombol tetap normal).
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (useHorizontalLayout) {
                        Modifier.pointerInput(Unit) {
                            var totalDragPx = 0f
                            val thresholdPx = TAB_SWIPE_THRESHOLD_DP.dp.toPx()
                            detectHorizontalDragGestures(
                                onDragStart = { totalDragPx = 0f },
                                onDragEnd = {
                                    val delta = tabSwipeDelta(totalDragPx, thresholdPx)
                                    totalDragPx = 0f
                                    if (delta != 0) latestOnSwipeTab(delta)
                                },
                                onDragCancel = { totalDragPx = 0f },
                                onHorizontalDrag = { _, dragAmount -> totalDragPx += dragAmount }
                            )
                        }
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.TopCenter
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                // Batch 220: `.padding(22.dp)` DIPINDAH ke bawah (setelah verticalScroll + navigationBarsPadding).
                // Sebelumnya padding berada DI LUAR verticalScroll sehingga viewport scroll (yang meng-clip isi)
                // mengecil persis di tepi konten: bayangan/bevel tombol ikon header (Pengaturan, Bantuan) di
                // sudut kanan-atas terpotong = tampak terdistorsi di SEMUA tema. Tata letak isi identik (22dp
                // di semua sisi), hanya batas clip yang sekarang mencakup margin itu.
                // Batch 100 (laporan user: "keterbatasan scrolling/tampilan ruang tab
                // masih jelas terasa" — SETELAH fix tab-bar & shadow Batch 99, jadi bug
                // BEDA, bukan regresi Batch 99). Root cause: Column ini SEBELUMNYA
                // (Batch 97) SENGAJA TIDAK diberi scroll saat mode horizontal, karena
                // HorizontalPager di bawah pakai Modifier.weight(1f) — weight BUTUH
                // parent dengan tinggi TERBATAS (bukan scrollable, yang akan memberi
                // constraint tinggi TAK TERHINGGA ke children & bikin crash runtime
                // "measured with an infinity maximum height constraints" kalau
                // dipertahankan begitu saja). Konsekuensinya: tinggi HorizontalPager =
                // SISA layar SETELAH dikurangi header + PowerToggleRow + waveform +
                // SEMUA banner kondisional (status/crash/recovery/update/koneksi/izin
                // notifikasi/unsupported) — yang SEMUANYA tetap sengaja di luar tab
                // (keputusan Batch 94, TIDAK diubah batch ini). Saat beberapa banner
                // aktif bersamaan, sisa ruang buat pager bisa jadi sangat sempit — ini
                // akar "ruang tab terasa terbatas", beda dari 2 bug Batch 99 (lebar
                // tab-bar & shadow terpotong).
                // Fix: Column ini SEKARANG scroll di KEDUA mode (dulu cuma mode
                // vertikal) — HorizontalPager TIDAK lagi pakai weight(1f) (lihat
                // komentar di deklarasinya), diganti tinggi eksplisit proporsional
                // tinggi layar, supaya tab SELALU dapat ruang tampil besar & KONSISTEN,
                // tidak lagi tergantung berapa banyak banner yang sedang aktif. Header/
                // banner TIDAK hilang (tetap ada, tinggal discroll ke atas), cuma
                // sekarang tidak lagi memaksa pager mengecil. Mode vertikal (default)
                // 0 perubahan perilaku — sudah pakai verticalScroll+navigationBarsPadding
                // sama persis sejak Batch 97.
                .verticalScroll(mainScrollState, enabled = mainScrollState.maxValue > 0)
                .navigationBarsPadding()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        if (kontrolPage != KONTROL_PAGE_HUB) {
        KontrolDestination()
        } else if (tampilanPage != TAMPILAN_PAGE_HUB) {
        TampilanDestination()
        } else if (bantuanPage != BANTUAN_PAGE_HUB) {
        BantuanDestination()
        } else if (izinPage != IZIN_PAGE_HUB) {
        IzinDestination()
        } else {
        // Batch 220: Column judul diberi weight(1f) + jarak 8dp ke ikon. Sebelumnya Column tanpa weight diukur
        // lebih dulu dgn lebar penuh, jadi subjudul panjang (ID: "Efek berlaku ke seluruh audio sistem", apalagi
        // font besar) menyisakan ruang sempit untuk 2 tombol ikon -> terjepit/terpotong. Dgn weight, tombol ikon
        // (anak non-weight) diukur DULU selebar aslinya; judul & subjudul membungkus (B427).
        // Batch 289: subjudul dipindah ke BAWAH baris judul+ikon (lebar penuh). Sebelumnya subjudul ikut kolom
        // `weight(1f)` di samping 2 tombol ikon -> "Efek berlaku ke seluruh audio / sistem" patah dengan 1 kata
        // yatim di baris ke-2 (screenshot). Judul & subjudul membungkus (B427), tombol ikon
        // tetap diukur dulu selebar aslinya.
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Batch 12: judul warna SOLID onBackground (bukan gradient-clip lagi) —
                // kontras maksimum, konsisten di dark & light theme.
                Text(
                    stringResource(R.string.app_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                ObsidianSlot(R.drawable.obs_art_header, 72.dp, 39.dp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SkeuIconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.cd_settings))
                    }
                    SkeuIconButton(onClick = onOpenHelp) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = stringResource(R.string.cd_help))
                    }
                }
            }
            Text(
                stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.bodySmall
            )
            AuroraGlyphCrown(Modifier.padding(top = 8.dp)) // Batch 394: hanya tema HUD (Aurora Borealis); lain = tanpa gambar/tata letak
        }

        // Batch 13: power toggle "Aktif/Nonaktif". Ditaruh persis di posisi yang sama
        // seperti mockup: tepat di bawah header, sebelum status card service.
        PowerToggleRow()

        val flatTheme = LocalReliefTokens.current.flat
        // Motif waveform kecil — signature visual "audio" yang hidup, bukan sekadar dekorasi acak.
        Row(
            modifier = Modifier.height(24.dp).padding(start = 4.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            HEADER_WAVE_HEIGHTS.forEachIndexed { i, h ->
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight(h)
                        .clip(if (flatTheme) RectangleShape else RoundedCornerShape(2.dp))
                        .background(if (flatTheme) SUBZERO_WAVE_BRUSHES[i % SUBZERO_WAVE_BRUSHES.size] else HEADER_WAVE_BRUSH)
                )
            }
        }

        ServiceStatusBadge(onRestartService = onRestartService)
        CrashBanner(onCrashLogsDeleted = { showSnackbar(context.getString(R.string.crash_logs_deleted_message)) })
        ControlRecoveryBanner(
            needsRecovery = needsControlRecovery(
                bassEffectState, virtualizerEffectState, loudnessEffectState, equalizerEffectState, compressorEffectState
            ),
            onRetryControl = onRetryControl,
            onRetryAttempted = { showSnackbar(context.getString(R.string.control_recovery_snackbar)) }
        )
        UpdateBanner(
            updateInfo = updateInfo,
            downloadProgress = updateDownloadProgress,
            installing = updateInstalling,
            hasDownloadedUpdate = hasDownloadedUpdate,
            onDownload = onDownloadUpdate,
            onReinstall = onReinstallUpdate
        )
        // Fase 0 item #9: ditaruh SETELAH ControlRecoveryBanner (info < warning secara
        // prioritas visual, banner error lebih penting dilihat duluan kalau dua-duanya
        // kebetulan tampil bersamaan — mis. route pindah DAN gagal CONTROL_LOST).
        OutputRouteBanner(
            routeInfo = lastOutputRouteInfo,
            dismissed = outputRouteInfoDismissed,
            onDismiss = onDismissOutputRouteInfo
        )

        when (connectionState) {
            BoosterViewModel.ConnectionState.CONNECTING -> {
                SkeuCard {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text(stringResource(R.string.connection_loading), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            BoosterViewModel.ConnectionState.ERROR -> {
                SkeuTintedCard(tint = MaterialTheme.colorScheme.error) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            Text(
                                stringResource(R.string.connection_error_title),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Text(
                            stringResource(R.string.connection_error_body),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                        )
                        CompositionLocalProvider(LocalIndication provides NoRippleIndication) {
                            SkeuButton(onClick = {
                                onRetryConnection()
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }) {
                                Text(stringResource(R.string.connection_retry))
                            }
                        }
                    }
                }
            }
            BoosterViewModel.ConnectionState.CONNECTED -> { /* tidak perlu tampilkan apa-apa */ }
        }

        if (!notificationPermissionGranted) {
            SkeuTintedCard(tint = MaterialTheme.colorScheme.error) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.NotificationsOff, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        Text(
                            stringResource(R.string.notif_perm_title),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Text(
                        stringResource(R.string.notif_perm_body),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                    )
                    CompositionLocalProvider(LocalIndication provides NoRippleIndication) {
                        SkeuButton(onClick = {
                            onOpenNotificationSettings()
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }) {
                            Text(stringResource(R.string.notif_perm_button))
                        }
                    }
                }
            }
        }

        // Batch 416: HANYA mode gulir vertikal (default). Mode tab horizontal = layar viewport-fit tanpa gulir; pembatas (±35 dp dgn jarak) membuat hub tab
        // Tampilan/Bantuan/Izin meluap + terpotong (video HP user setelah B415).
        if (!useHorizontalLayout) AuroraGlyphDivider() // Batch 415: hanya tema HUD (Aurora Borealis); lain = tanpa gambar/tata letak

        // Batch 120 (Fase 8E, part 2/2 - lihat PROJECT_STATE.md RESUME POINT): kartu
        // spectrum visualizer. 3 kondisi tampilan: (a) izin RECORD_AUDIO belum ada ->
        // tombol minta izin, (b) izin ada tapi Visualizer gagal/tidak didukung device
        // (FAILED/UNAVAILABLE) -> pesan singkat, (c) ENABLED -> render bar live. Cek izin
        // dibaca LANGSUNG di sini (bukan lewat parameter tambahan dari MainActivity) —
        // `ContextCompat.checkSelfPermission` murni baca state OS, tidak perlu utuh
        // dari ViewModel/Service seperti `visualizerEffectState`/`spectrumLevels`.
        val recordAudioLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { onRecordAudioPermissionResult() }
        val recordAudioGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        // Batch 438: kartu hilang SEPENUHNYA bila dimatikan di Pengaturan. `remember` (bukan Saveable) = dibaca ulang tiap layar utama tampil lagi.
        val showSpectrum = remember { PrefsHelper.getShowSpectrum(context) }
        if (showSpectrum) {
            DisposableEffect(Unit) {
                onSpectrumVisible(true)
                onDispose { onSpectrumVisible(false) }
            }
            SkeuTintedCard(tint = MaterialTheme.colorScheme.primary) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(
                            stringResource(R.string.spectrum_title),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    when {
                        !recordAudioGranted -> {
                            Text(
                                stringResource(R.string.spectrum_perm_body),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                            )
                            CompositionLocalProvider(LocalIndication provides NoRippleIndication) {
                                SkeuButton(onClick = {
                                    recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }) {
                                    Text(stringResource(R.string.spectrum_perm_button))
                                }
                            }
                        }
                        visualizerEffectState == AudioEnhancerService.EffectState.ENABLED -> {
                            val spectrumModifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .padding(top = 8.dp)
                            // Tema Retro: meteran jarum + monitor gelombang di slot yang sama (0 dp tambahan).
                            if (appThemeStyleKey == PrefsHelper.APP_THEME_RETRO_HARDWARE) {
                                RetroSpectrumDeck(spectrumLevels, spectrumModifier)
                            } else {
                                SpectrumBars(
                                    levels = spectrumLevels,
                                    color = MaterialTheme.colorScheme.primary,
                                    multiTone = LocalReliefTokens.current.flat,
                                    // Subzero: spektrum duduk di jendela sonar cekung (tinggi total tetap 64 dp).
                                    modifier = if (LocalReliefTokens.current.flat) {
                                        Modifier
                                            .fillMaxWidth()
                                            .height(64.dp)
                                            .padding(top = 8.dp)
                                            .reliefRecessed(LocalReliefTokens.current, RectangleShape)
                                            .padding(6.dp)
                                    } else {
                                        spectrumModifier
                                    }
                                )
                            }
                        }
                        else -> {
                            // FAILED atau UNAVAILABLE-padahal-izin-ada = device/effect tidak
                            // didukung — bukan lagi soal izin (recordAudioGranted true di sini).
                            Text(
                                stringResource(R.string.spectrum_failed_body),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        if (!bassSupported || !virtualizerSupported || !loudnessSupported) {
            SkeuTintedCard(tint = MaterialTheme.colorScheme.error) {
                Text(
                    stringResource(R.string.unsupported_banner),
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        } else if ((bassSupported && !bassStrengthSupported) || (virtualizerSupported && !virtualizerStrengthSupported)) {
            SkeuTintedCard(tint = MaterialTheme.colorScheme.primary) {
                Text(
                    stringResource(R.string.strength_unsupported_banner),
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Batch 94: SEBELUMNYA Kontrol/Equalizer Manual/Tampilan/Bantuan adalah sederet
        // SkeuCard vertikal panjang dalam 1 scroll raksasa (user harus scroll jauh buat
        // sampai ke kartu baterai/autostart di paling bawah). Dipecah jadi 3 tab
        // ("Kontrol" [reuse controls_title, 0 string baru] / "Tampilan" / "Bantuan"). Isi
        // tiap tab (kartu, logic, helper) TIDAK diubah sama sekali, cuma dikelompokkan
        // ulang: tab "Kontrol" = Preset Cepat + kartu Bass/Virtualizer/Loudness +
        // Equalizer Manual (persis susunan lama paling atas); tab "Tampilan" = 4 toggle
        // tema (dynamic color/Aurora Glass/Skeuomorphism/Studio Equalizer); tab "Bantuan"
        // = kartu baterai&autostart + tombol "Lihat penjelasan lengkap".
        //
        // Batch 103 (keputusan eksplisit user, dipilih dari 2 opsi arsitektur yang
        // ditawarkan — bukan tuning kecil): swipe antar-tab (`HorizontalPager`, Batch
        // 94-96) DIHAPUS TOTAL, diganti klik tab biasa. Alasan: Batch 101 (padding 16dp)
        // cuma MENYEMBUNYIKAN 2 clip shadow fisik, bukan menghilangkannya — akarnya
        // adalah kombinasi `.verticalScroll` INTERNAL per-halaman (Batch 94, scroll
        // independen per tab) yang dibungkus `HorizontalPager` bertinggi TETAP
        // (`pagerHeight`, Batch 100). Selama kombinasi itu ada, clip fisik SELALU ada
        // (cuma bisa disembunyikan lewat padding, tidak bisa dihilangkan tanpa scope
        // lebih besar dari bugfix: auto-height pager custom measurement ATAU hapus
        // swipe). User pilih hapus swipe. Konsekuensinya: 0 lagi `HorizontalPager`, 0
        // lagi Column/scroll bersarang per-halaman — konten tab yang dipilih
        // (`selectedTabIndex`) sekarang dirender LANGSUNG sebagai child Column
        // pembungkus utama (persis pola mode vertikal, `TabPageContent` dipanggil flat),
        // jadi cuma ADA 1 scrollport (Column pembungkus utama) di KEDUA mode sekarang —
        // clip fisik yang tersisa cuma 1: tepi layar sungguhan dekat notifikasi device.
        // Trade-off yang DISADARI (bukan bug): gesture swipe-antar-tab HILANG, ganti tap
        // label tab. Efek SAMPING yang MENGUNTUNGKAN (konsekuensi alami, bukan tuning
        // terpisah): inset horizontal kartu mode horizontal sekarang SAMA dengan mode
        // vertikal (22dp dari Column pembungkus utama, bukan lagi 22+16=38dp seperti
        // dicatat Batch 99 — Column per-halaman & padding 16dp-nya sudah tidak ada lagi).
        if (useHorizontalLayout) {
        // Batch 355 (audit anti-jank): daftar label dibuat ulang hanya bila teksnya berubah (ganti bahasa), bukan tiap rekomposisi layar utama.
        val tabControls = stringResource(R.string.controls_title)
        val tabDisplay = stringResource(R.string.tab_display_label)
        val tabHelp = stringResource(R.string.tab_help_label)
        val tabPermissions = stringResource(R.string.tab_permissions_label)
        val tabLabels = remember(tabControls, tabDisplay, tabHelp, tabPermissions) {
            listOf(tabControls, tabDisplay, tabHelp, tabPermissions)
        }
        // Batch 103: `selectedTabIndex` gantikan `pagerState.currentPage` sebagai sumber
        // kebenaran tab aktif — `rememberSaveable` (BUKAN `remember` polos, wajib
        // bertahan dari rotasi/rekonfigurasi perangkat, Int primitif otomatis Saveable).
        // Batch 141: deklarasi `selectedTabIndex` DIPINDAH ke atas (dekat `useHorizontalLayout`)
        // supaya swipe lintas tab di Box induk bisa mengubahnya — tetap `rememberSaveable`.
        // Batch 95 (keluhan user, 3 screenshot: label "Kontrol"/"Bantuan" kepotong
        // gantian tergantung tab mana yang aktif): SEBELUMNYA ScrollableTabRow — buat
        // cuma 3 label pendek ("Kontrol"/"Tampilan"/"Bantuan"), lebar wajib-scroll
        // Material3 per-Tab (minWidth 90.dp) bikin baris ini SELALU lebih lebar dari
        // layar, jadi auto-scroll-ke-tab-aktif justru bikin tab LAIN kepotong di ujung
        // (tab pertama kepotong pas tab ke-3 dipilih, tab ke-3 kepotong pas tab pertama
        // dipilih — persis 2 dari 3 screenshot user). TabRow biasa (non-scrollable)
        // bagi lebar layar rata ke SEMUA tab sekaligus, jadi 3 label selalu utuh
        // kelihatan bareng, gak pernah kepotong apa pun tab yang aktif — cocok karena
        // jumlah tab TETAP 3 (bukan kandidat nambah tab lagi ke depan yang butuh
        // scroll sungguhan).
        // Batch 99: ganti lagi ke ScrollableTabRow (`edgePadding = 0.dp`, BUKAN bug Batch
        // 95 balik — akarnya edgePadding bawaan, sudah dihilangkan, bukan komponennya).
        // Batch 103: komponen tab-bar ini SENDIRI tidak disentuh, cuma sumber
        // `selectedTabIndex`/`onClick`-nya yang berubah (lihat di bawah — langsung set
        // index, TIDAK lagi lewat `pagerState.animateScrollToPage`/coroutine).
        // Batch 184: bilah tab fisik (palung cekung + tab terpilih timbul) di tema berkedalaman
        // fisik; tema lain menjalankan ScrollableTabRow di bawah ini apa adanya (lambda `legacy`).
        // Batch 424: `haptics` tak stabil, jadi lambda di-`remember` agar bilah tab bisa di-skip.
        val onTabSelect: (Int) -> Unit = remember(haptics) {
            { index ->
                selectedTabIndex = index
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
        SkeuTabBar(
            labels = remember(tabLabels) { SkeuTabLabels(tabLabels) },
            selectedIndex = selectedTabIndex,
            onSelect = onTabSelect
        ) {
        // Batch 364 (anti-scrolling tahap 3b): `TabRow` (lebar dibagi rata, tanpa geser horizontal) menggantikan `ScrollableTabRow`;
        // 4 label pendek selalu muat, label panjang/fontScale besar membungkus (bukan terpotong).
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = Color.Transparent,
            divider = {}
        ) {
            tabLabels.forEachIndexed { index, label ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = {
                        selectedTabIndex = index
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = LocalSkeuTokens.current.mutedText,
                    text = {
                        Text(
                            label,
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }
        }

        // Batch 103: dulu di sini ada `HorizontalPager` + Column per-halaman ber-scroll
        // sendiri (sumber clip ganda, lihat komentar panjang di atas `if` block) —
        // sekarang tab yang dipilih dirender langsung, ikut scroll Column pembungkus
        // utama, 0 kotak/scroll bersarang lagi.
        TabPageContent(selectedTabIndex)
        } else {
        TabPageContent(0)
        TabPageContent(1)
        TabPageContent(2)
        TabPageContent(3)
        }
        }
        }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            // Batch 288: + navigationBarsPadding (edge-to-edge) supaya snackbar tidak tertutup bilah navigasi.
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
            // Batch 289: snackbar bertema (pelat tema), bukan `Snackbar` Material bawaan yang putih polos.
            snackbar = { data -> SkeuSnackbar(data) }
        )
    }
}

/** Batch 486: nada ubin di Subzero. Aksen fitur dipetakan [subzeroFeatureTone]; ubin ber-aksen `primary` dibedakan per ikon; warna lain
 *  (mis. `error`) tidak disentuh. */
private fun subzeroTileTone(icon: ImageVector, accent: Color, primary: Color, flat: Boolean): Color {
    if (!flat || accent != primary) return subzeroFeatureTone(accent, flat)
    return when (icon) {
        Icons.Filled.Tune -> SubzeroSand
        Icons.Filled.Palette -> SubzeroLavender
        Icons.Filled.Shield, Icons.Filled.CheckCircle -> SubzeroSage
        Icons.Filled.GraphicEq, Icons.Filled.Backup -> SubzeroPeriwinkle
        Icons.Filled.BugReport, Icons.AutoMirrored.Filled.HelpOutline -> SubzeroCoral
        else -> accent
    }
}

/** Batch 399 (dipakai ulang tab Tampilan B400, +[trailing]/[stateText] untuk ubin sakelar): ubin navigasi tab Kontrol — pintu ke halaman penuh (Preset Cepat / Kontrol). Lencana ikon bergradasi statis (dibuat sekali per aksen),
 *  judul + ringkasan keadaan langsung, panah di kanan; umpan balik sentuh = [SkeuTile] (cekung langsung). Tanpa animasi, tanpa elipsis. */
@Composable
internal fun KontrolNavTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    baseAccent: Color,
    stateText: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    val relief = LocalReliefTokens.current
    // Batch 486: Subzero memberi tiap ubin nada sendiri; tema lain memakai aksen pemanggil apa adanya.
    val accent = subzeroTileTone(icon, baseAccent, MaterialTheme.colorScheme.primary, relief.flat)
    val badge = remember(accent) { Brush.linearGradient(listOf(accent.copy(alpha = 0.34f), accent.copy(alpha = 0.10f))) }
    // Batch 402: varian padat (tab Bantuan + tab Izin, 3 ubin harus muat tanpa gulir & tanpa terpotong; padding vertikal 10 -> 8 dp setelah video HP v402): padding, lencana, ikon, jarak, dan judul lebih kecil.
    val baseTitle = MaterialTheme.typography.titleMedium
    val titleStyle = remember(compact, baseTitle) { if (compact) baseTitle.copy(fontSize = 14.sp, lineHeight = 20.sp) else baseTitle }
    val tilePadH = if (compact) 12.dp else 16.dp
    val tilePadV = if (compact) 8.dp else 16.dp
    val badgeSize = if (compact) 40.dp else 52.dp
    val badgeIconSize = if (compact) 22.dp else 28.dp
    val rowGap = if (compact) 10.dp else 14.dp
    val hud = LocalSkeuTokens.current.depth?.ornament?.kind == DepthOrnamentKind.HUD
    val themedShape: Shape = if (hud) BorealHexShape else RoundedCornerShape(if (compact) 12.dp else 16.dp) // Batch 419: `⬡` Modul
    val badgeShape: Shape = if (LocalReliefTokens.current.flat) SubzeroBadgeShape else themedShape
    val badgeEdge = if (relief.flat) Modifier.border(1.dp, accent.copy(alpha = 0.75f), badgeShape) else Modifier
    SkeuTile(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        // Batch 471: ubin sakelar -> deskripsi selebar kartu di bawah baris judul (dulu terjepit ikon + sakelar, 5 baris).
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { if (stateText != null) stateDescription = stateText }
                .padding(horizontal = tilePadH, vertical = tilePadV),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(rowGap)
            ) {
                Box(
                    modifier = Modifier.size(badgeSize).clip(badgeShape).background(badge).then(badgeEdge),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(badgeIconSize))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = titleStyle, fontWeight = FontWeight.Bold)
                    if (trailing == null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = LocalSkeuTokens.current.mutedText)
                }
                ObsidianTileArt(title, compact)
                // Batch 400: ubin sakelar (Warna ikut wallpaper) memakai [trailing] = SkeuSwitch; ubin navigasi tetap panah.
                if (trailing != null) {
                    trailing()
                } else {
                    NavTileChevron(accent = accent, compact = compact)
                }
            }
            if (trailing != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = LocalSkeuTokens.current.mutedText)
            }
        }
    }
}

/** Batch 419 (Aurora Borealis Fase 4, penanda `⬡` Modul): lencana ikon ubin navigasi hub berbentuk segi enam (ujung atas/bawah) di tema HUD; bentuk dibuat SEKALI (nilai level
 *  atas, bukan di komposisi) dan memakai kotak lencana yang SAMA (40/52 dp) = 0 dp tinggi/lebar tambahan. Tema lain tetap kotak membulat. */
private val BorealHexShape = GenericShape { size, _ ->
    moveTo(size.width / 2f, 0f)
    lineTo(size.width, size.height * 0.25f)
    lineTo(size.width, size.height * 0.75f)
    lineTo(size.width / 2f, size.height)
    lineTo(0f, size.height * 0.75f)
    lineTo(0f, size.height * 0.25f)
    close()
}

/** Batch 419 (penanda `✦` Sorotan): ikon di kiri judul banner update. Tema HUD + glyph ada (`Paint.hasGlyph` sekali) = `✦` di slot SAMA (18 dp, 0 dp tambahan), dekoratif
 *  (tanpa semantik); selain itu ikon `SystemUpdate` lama. */
@Composable
private fun UpdateBannerIcon() {
    val tint = MaterialTheme.colorScheme.primary
    val hud = LocalSkeuTokens.current.depth?.ornament?.kind == DepthOrnamentKind.HUD
    val glyphOk = remember(hud) { hud && android.graphics.Paint().hasGlyph("✦") }
    if (glyphOk) {
        Box(modifier = Modifier.size(18.dp).clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
            Text("✦", color = tint, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
        }
    } else {
        Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
    }
}

/** Batch 418 (Aurora Borealis Fase 4, penanda item `▸` Aksi): panah ubin navigasi hub. Tema HUD (Aurora Borealis) memakai glyph `▸` statis di slot SAMA (24/28 dp) =
 *  0 dp tinggi/lebar tambahan; tema lain, atau font HP tanpa glyph (`Paint.hasGlyph`, diperiksa sekali), tetap memakai ikon panah lama (tanpa pengganti ASCII). */
@Composable
private fun NavTileChevron(accent: Color, compact: Boolean) {
    val side = if (compact) 24.dp else 28.dp
    val hud = LocalSkeuTokens.current.depth?.ornament?.kind == DepthOrnamentKind.HUD
    val glyphOk = remember(hud) { hud && android.graphics.Paint().hasGlyph("▸") }
    if (glyphOk) {
        Box(modifier = Modifier.size(side).clearAndSetSemantics { }, contentAlignment = Alignment.Center) { // Batch 419: glyph dekoratif, TalkBack tak membacanya
            Text("▸", color = accent, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
        }
    } else {
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = accent, modifier = Modifier.size(side))
    }
}

/** Batch 362: satu baris ubin kontrol (2 kolom, tinggi disamakan lewat IntrinsicSize.Min). */
@Composable
private fun ControlTileRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

/** Pratinjau = RemoteViews widget asli yang di-inflate di dalam app; tanpa PendingIntent, jadi tak bisa men-toggle. */
@Composable
private fun WidgetSkinPreview(skin: WidgetSkin, running: Boolean, description: String) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
    val widthDp = maxWidth.value.toInt()
    AndroidView(
        factory = { FrameLayout(it) },
        update = { frame ->
            frame.removeAllViews()
            frame.addView(BoosterWidgetProvider.render(frame.context, skin, running, widthDp, 84).apply(frame.context, frame))
        },
        modifier = Modifier.fillMaxWidth().height(84.dp).clearAndSetSemantics { contentDescription = description }
    )
    }
}

/** Batch 362/363: ubin kontrol = pintu ke `ModalBottomSheet`. Tata letak SERAGAM di semua ubin supaya simetris: baris atas = ikon (kiri) +
 *  nilai (kanan), judul di bawah dgn slot 2 baris (`minLines = 2`) -> tinggi semua ubin sama di fontScale normal; teks membungkus (tanpa
 *  ellipsis) dan tinggi mengikuti fontScale. Umpan balik sentuh (cekung langsung) = [SkeuTile]. `enabled=false` hanya meredupkan; ketukan
 *  tetap membuka sheet supaya teks bantuan ("tidak didukung"/"kontrol hilang") terbaca. */
@Composable
private fun ControlTile(
    title: String,
    icon: ImageVector,
    baseAccent: Color,
    valueLabel: String?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    val accent = subzeroTileTone(icon, baseAccent, MaterialTheme.colorScheme.primary, LocalReliefTokens.current.flat)
    SkeuTile(onClick = onClick, modifier = modifier, enabled = enabled, selected = selected) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
                if (selected) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                } else if (valueLabel != null) {
                    Text(valueLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, minLines = 2, color = if (selected) accent else Color.Unspecified)
        }
    }
}

/** Batch 362: kartu pembungkus isi sheet kontrol (pola sama dgn kartu gabungan lama: SkeuCard + padding 16dp). */
@Composable
private fun SheetCard(content: @Composable ColumnScope.() -> Unit) {
    SkeuCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

/** Batch 190: pembungkus parameter [EqualizerSection] supaya fungsi itu bisa di-SKIP saat rekomposisi parent
 *  (semua isi stabil; `equals` data class membandingkan isi list). Hanya data baca-saja dari ViewModel. */
@Immutable
private data class EqualizerBands(
    val count: Int,
    val levelMin: Short,
    val levelMax: Short,
    val centerFreqsHz: List<Int>,
    val initialLevels: List<Short>
)

/** Bagian equalizer manual per-pita-frekuensi — collapsible, disembunyikan by default supaya
 *  tidak membanjiri layar utama (fitur lanjutan, kebanyakan user cukup pakai preset/slider utama). */
@Composable
private fun EqualizerSection(
    bands: EqualizerBands,
    resetKey: Int = 0,
    effectState: AudioEnhancerService.EffectState = AudioEnhancerService.EffectState.ENABLED,
    startExpanded: Boolean = false,
    onBandChange: (Int, Short) -> Unit
) {
    val bandCount = bands.count
    val levelMin = bands.levelMin
    val levelMax = bands.levelMax
    val centerFreqsHz = bands.centerFreqsHz
    val initialLevels = bands.initialLevels
    var expanded by remember { mutableStateOf(startExpanded) }
    val levels = remember(bandCount, resetKey) {
        mutableStateListOf(*Array(bandCount) { i -> initialLevels.getOrElse(i) { 0 } })
    }
    val haptics = rememberAppHaptics()
    // Batch 59: subtitle ganti pesan singkat saat CONTROL_LOST/FAILED — string
    // DIPAKAI ULANG dari feature_help_control_lost/feature_help_failed (sudah ada
    // sejak Batch 58 buat Bass/Virtualizer/Loudness), 0 string baru ditambah,
    // parity ID/EN tetap 105/105.
    val subtitleText = when (effectState) {
        AudioEnhancerService.EffectState.CONTROL_LOST -> stringResource(R.string.feature_help_control_lost)
        AudioEnhancerService.EffectState.FAILED -> stringResource(R.string.feature_help_failed)
        else -> stringResource(R.string.eq_subtitle)
    }

    SkeuCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) {
                        expanded = !expanded
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                // Batch 292: panah buka/tutup sejajar BARIS JUDUL (Top), sama seperti ikon di kiri; sebelumnya
                // CenterVertically menaruhnya di tengah blok 3 baris (tampak sejajar baris subjudul, screenshot v290).
                verticalAlignment = Alignment.Top
            ) {
                // Batch 289: blok judul diberi `weight(1f)` + ikon sejajar BARIS JUDUL (bukan tengah blok). Sebelumnya Row ini
                // tanpa weight diukur lebih dulu selebar penuh sehingga panah buka/tutup di kanan tak kebagian ruang (tidak
                // tampak di screenshot), dan ikon di tengah blok 3 baris tampak sejajar baris ke-2 (bukan judul).
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 2.dp).size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.eq_title), fontWeight = FontWeight.Bold)
                        Text(
                            subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalSkeuTokens.current.mutedText
                        )
                    }
                }
                Icon(
                    if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) stringResource(R.string.cd_eq_collapse) else stringResource(R.string.cd_eq_expand)
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                // Batch 135: tombol reset SEMUA band ke 0 mB (flat). Jalur sama persis dgn
                // slider/kurva (`levels[band] = ...` + `onBandChange`) dan reset preset
                // Flat (`onEqualizerBand(band, 0)`) — 0 logic baru di Service/ViewModel.
                // Nonaktif kalau semua band sudah flat.
                val resetLevel = 0.coerceIn(levelMin.toInt(), levelMax.toInt()).toShort()
                // Batch 188: derivedStateOf — SEBELUMNYA `levels.all{}` dibaca langsung di scope
                // EqualizerSection → SELURUH kartu (kurva + semua slider band) recompose tiap tick
                // drag. Sekarang scope ini hanya recompose saat status flat/tidak-flat berubah;
                // tiap slider band membaca `levels[band]` di scope `EqBandSlider` miliknya sendiri.
                val allFlat by remember(bandCount, resetKey, resetLevel) { derivedStateOf { levels.all { it == resetLevel } } }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    val resetAll = {
                        for (band in 0 until bandCount) {
                            levels[band] = resetLevel
                            onBandChange(band, resetLevel)
                        }
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    if (LocalAppThemeStyle.current == AppThemeStyle.STUDIO_EQ) {
                        HifiResetKey(enabled = !allFlat, onClick = resetAll)
                    } else {
                        SkeuOutlinedButton(onClick = resetAll, enabled = !allFlat) {
                            Text(stringResource(R.string.eq_reset))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                // Batch 133: kurva drag-point di atas slider — pelengkap, bukan
                // pengganti (lihat KDoc EqCurveEditor.kt). Share instance `levels`
                // yang sama dgn slider di bawah: drag kurva langsung nge-update
                // slider (dan sebaliknya), 0 state kedua.
                EqCurveEditor(
                    // Subzero: kurva EQ digambar di atas peta dasar laut cekung.
                    modifier = if (LocalReliefTokens.current.flat) {
                        Modifier.reliefRecessed(LocalReliefTokens.current, RectangleShape)
                    } else {
                        Modifier
                    },
                    bandCount = bandCount,
                    levelMin = levelMin,
                    levelMax = levelMax,
                    frequencies = remember(centerFreqsHz) { EqBandFrequencies(centerFreqsHz) },
                    levels = levels,
                    onBandChange = { band, level ->
                        if (levels[band] != level) {
                            levels[band] = level
                            onBandChange(band, level)
                        }
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
                for (band in 0 until bandCount) {
                    EqBandSlider(
                        band = band,
                        freqHz = centerFreqsHz.getOrElse(band) { 0 },
                        levels = levels,
                        levelMin = levelMin,
                        levelMax = levelMax,
                        onBandChange = onBandChange
                    )
                }
            }
        }
    }
}

/** Batch 188: 1 slider band = scope recompose sendiri — hanya band yang digeser yang recompose
 *  (sebelumnya semua band + kurva ikut recompose tiap tick). Perilaku/tampilan identik. */
@Composable
private fun EqBandSlider(
    band: Int,
    freqHz: Int,
    levels: MutableList<Short>,
    levelMin: Short,
    levelMax: Short,
    onBandChange: (Int, Short) -> Unit
) {
    val level = levels[band]
    val hifi = LocalAppThemeStyle.current == AppThemeStyle.STUDIO_EQ
    // Batch 189: `graphicsLayer()` = layer render per band — geser 1 slider hanya me-rekam ulang band itu,
    // bukan seluruh kartu EQ (kurva + 5 slider + permukaan pelat).
    // Batch 292: jarak antar band 16dp (di LUAR layer) + jarak label->slider 0dp. Terukur dari screenshot v290: label
    // band berjarak ~127px ke slidernya sendiri tapi ~102px ke slider band di atasnya (label lebih dekat ke slider
    // yang SALAH). Kini kira-kira 105px (label->slider sendiri) vs 145px (slider -> label band berikutnya).
    Box(modifier = Modifier.padding(top = if (band > 0) 16.dp else 0.dp).graphicsLayer()) {
        FeatureControl(
            sliderTopGap = 0.dp,
            // Batch 296: nilai band plus-minus -> isian dari 0 mB (bukan dari kiri). B297: tanpa garis penanda 0 mB.
            fillOrigin = 0f,
            title = formatFreqLabel(freqHz),
            helpText = "",
            value = level.toFloat(),
            valueLabel = "$level mB",
            onValueChange = {
                val newLevel = it.toInt().toShort()
                if (newLevel != levels[band]) {
                    levels[band] = newLevel
                    onBandChange(band, newLevel)
                }
            },
            valueRange = levelMin.toFloat()..levelMax.toFloat(),
            step = 50f,
            accentColor = if (hifi) MaterialTheme.colorScheme.primary else EqualizerAccent,
            accentColor2 = if (hifi) MaterialTheme.colorScheme.primary else EqualizerAccent2,
            wrapInCard = false
        )
    }
}

internal fun formatFreqLabel(hz: Int): String =
    if (hz >= 1000) "${hz / 1000} kHz" else "$hz Hz"

private val HifiKeyFace = listOf(Color(0xFF46587F), Color(0xFF2D3B5C), Color(0xFF243049))
private val HifiKeyRim = listOf(Color(0xFFC9D3E6), Color(0xFF5A6A8C), Color(0xFF2A344C))
private val HifiKeyWall = Color(0xFF0A0F1B)
private val HifiKeyText = Color(0xFFFFF1E4)
private const val HIFI_KEY_DISABLED_ALPHA = 0.45f

/** B531: tombol Reset Hi-Fi 78 (tuts navy timbul + lampu jingga; lampu padam saat semua pita sudah rata). Area sentuh 48 dp. */
@Composable
private fun HifiResetKey(enabled: Boolean, onClick: () -> Unit) {
    val lamp = if (enabled) MaterialTheme.colorScheme.primary else HifiKeyWall
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .drawWithCache {
                    val radius = CornerRadius(11.dp.toPx())
                    val face = Brush.verticalGradient(HifiKeyFace)
                    val rim = Brush.verticalGradient(HifiKeyRim)
                    val stroke = Stroke(width = 1.5.dp.toPx())
                    val wall = 4.dp.toPx()
                    onDrawBehind {
                        drawRoundRect(HifiKeyWall, topLeft = Offset(0f, wall), cornerRadius = radius)
                        drawRoundRect(face, cornerRadius = radius)
                        drawRoundRect(rim, cornerRadius = radius, style = stroke)
                    }
                }
                .heightIn(min = 40.dp)
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(Modifier.size(8.dp).drawBehind { drawCircle(lamp) })
            Text(
                stringResource(R.string.eq_reset),
                color = if (enabled) HifiKeyText else HifiKeyText.copy(alpha = HIFI_KEY_DISABLED_ALPHA),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
