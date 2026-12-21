package com.audioenhancer.booster

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

/**
 * Batch 354 (request user: tab dashboard pemantau perizinan): kebijakan MURNI (JVM, tanpa Android) untuk dashboard izin.
 * Hanya MEMBACA status + memberi pintasan ke layar sistem/kartu yang sudah ada; tidak memberi/mencabut izin sendiri
 * dan tidak menyentuh service/serah-terima/Effect Guard. Pembacaan status di UI (tab) = state OS langsung.
 */
internal enum class PermissionId { NOTIFICATIONS, BATTERY, DUMP, RECORD_AUDIO, INSTALL_PACKAGES, AUTO_NORMAL }

/** Batch 402: halaman tab Izin (disimpan `rememberSaveable` di `BoosterScreen`): 0 = ubin navigasi (tab; 3 ubin izin + B408 ubin Uji mesin), 1 = Izin inti, 2 = Izin opsional, 3 = Izin otomatis, 4 = Uji mesin (R8). */
internal const val IZIN_PAGE_HUB = 0
internal const val IZIN_PAGE_CORE = 1
internal const val IZIN_PAGE_OPTIONAL = 2
internal const val IZIN_PAGE_AUTO = 3
/** Batch 408: halaman Uji mesin (R8) — instrumentasi mekanisme mesin untuk build rilis (lihat `EngineProbe`). */
internal const val IZIN_PAGE_ENGINE = 4

/** CORE = tanpanya fungsi utama (always-on) terganggu; OPTIONAL = fitur tambahan; AUTOMATIC = izin normal otomatis saat pasang. */
internal enum class PermissionTier { CORE, OPTIONAL, AUTOMATIC }

internal data class PermissionEntry(val id: PermissionId, val tier: PermissionTier, val granted: Boolean)

internal enum class PermissionOverall { ALL_READY, OPTIONAL_MISSING, CORE_MISSING }

internal data class PermissionSummary(val ready: Int, val total: Int, val coreMissing: Int, val optionalMissing: Int)

internal object PermissionMonitorPolicy {

    /** Izin normal (otomatis saat pasang) yang diminta manifest dan dicek via `checkSelfPermission`. */
    val AUTO_PERMISSIONS: List<String> = listOf(
        "android.permission.MODIFY_AUDIO_SETTINGS",
        "android.permission.VIBRATE",
        "android.permission.FOREGROUND_SERVICE",
        "android.permission.RECEIVE_BOOT_COMPLETED",
        "android.permission.INTERNET"
    )

    /** `FOREGROUND_SERVICE_MEDIA_PLAYBACK` baru dikenal API 34; di bawah itu `checkSelfPermission` salah melapor DENIED, jadi tak dicek. */
    const val FGS_MEDIA_PLAYBACK = "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK"
    const val FGS_MEDIA_PLAYBACK_MIN_SDK = 34

    fun summarize(entries: List<PermissionEntry>): PermissionSummary = PermissionSummary(
        ready = entries.count { it.granted },
        total = entries.size,
        coreMissing = entries.count { !it.granted && it.tier == PermissionTier.CORE },
        optionalMissing = entries.count { !it.granted && it.tier != PermissionTier.CORE }
    )

    fun overall(summary: PermissionSummary): PermissionOverall = when {
        summary.coreMissing > 0 -> PermissionOverall.CORE_MISSING
        summary.optionalMissing > 0 -> PermissionOverall.OPTIONAL_MISSING
        else -> PermissionOverall.ALL_READY
    }

    /** Izin DUMP dianggap siap hanya saat benar-benar GRANTED (WORKING = belum selesai, bukan siap). */
    fun dumpReady(access: ReverbAccess): Boolean = access == ReverbAccess.GRANTED
}

private fun Context.openSystemScreen(intent: Intent) {
    try {
        if (this !is android.app.Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    } catch (e: Exception) {
        Log.w("PermissionDashboard", "gagal membuka layar sistem", e)
    }
}

private fun Context.autoPermissionsOk(): Boolean {
    val all = if (Build.VERSION.SDK_INT >= PermissionMonitorPolicy.FGS_MEDIA_PLAYBACK_MIN_SDK) {
        PermissionMonitorPolicy.AUTO_PERMISSIONS + PermissionMonitorPolicy.FGS_MEDIA_PLAYBACK
    } else {
        PermissionMonitorPolicy.AUTO_PERMISSIONS
    }
    return all.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }
}

private fun Context.canInstallPackages(): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) packageManager.canRequestPackageInstalls() else true

/**
 * Isi tab "Izin": Batch 402 = [page] HUB -> 3 ubin navigasi (Inti / Opsional / Otomatis, tanpa gulir); halaman penuh per kelompok lewat [onOpenPage]. Status notifikasi & baterai datang dari parameter
 * (dibaca ulang `MainActivity.onResume`); sisanya dibaca langsung dan dibaca ulang tiap ON_RESUME (user baru kembali dari Pengaturan).
 * Layout tanpa tinggi kaku, tanpa ellipsis, teks membungkus mengikuti fontScale.
 */
@Composable
internal fun PermissionDashboardTab(
    notificationGranted: Boolean,
    batteryUnrestricted: Boolean,
    backgroundRestricted: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onRequestBatteryExemption: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onRecordAudioResult: () -> Unit,
    page: Int = IZIN_PAGE_HUB,
    onOpenPage: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val haptics = rememberAppHaptics()
    var refreshTick by remember { mutableIntStateOf(0) }

    // Pendengar Shizuku berhitung referensi (start/stop berpasangan, sama seperti `DumpAccessCard`).
    DisposableEffect(context) {
        ShizukuGrant.start(context)
        val lifecycle = (context as? LifecycleOwner)?.lifecycle
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                ShizukuGrant.onResume(context)
                refreshTick++
            }
        }
        lifecycle?.addObserver(observer)
        onDispose {
            lifecycle?.removeObserver(observer)
            ShizukuGrant.stop()
        }
    }

    val recordAudioLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        refreshTick++
        onRecordAudioResult()
    }

    val dumpAccess = ShizukuGrant.access
    val recordAudioGranted = remember(refreshTick) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    }
    val installGranted = remember(refreshTick) { context.canInstallPackages() }
    val autoOk = remember(refreshTick) { context.autoPermissionsOk() }
    val dumpReady = PermissionMonitorPolicy.dumpReady(dumpAccess)

    val entries = remember(notificationGranted, batteryUnrestricted, dumpReady, recordAudioGranted, installGranted, autoOk) {
        listOf(
            PermissionEntry(PermissionId.NOTIFICATIONS, PermissionTier.CORE, notificationGranted),
            PermissionEntry(PermissionId.BATTERY, PermissionTier.CORE, batteryUnrestricted),
            PermissionEntry(PermissionId.DUMP, PermissionTier.OPTIONAL, dumpReady),
            PermissionEntry(PermissionId.RECORD_AUDIO, PermissionTier.OPTIONAL, recordAudioGranted),
            PermissionEntry(PermissionId.INSTALL_PACKAGES, PermissionTier.OPTIONAL, installGranted),
            PermissionEntry(PermissionId.AUTO_NORMAL, PermissionTier.AUTOMATIC, autoOk)
        )
    }
    val summary = remember(entries) { PermissionMonitorPolicy.summarize(entries) }
    val overall = PermissionMonitorPolicy.overall(summary)

    // Batch 402: ringkasan per kelompok untuk ubin tab (hitungan dari daftar yang sama dengan ringkasan lama).
    fun tierSummary(tier: PermissionTier): Pair<Int, Int> {
        val group = entries.filter { it.tier == tier }
        return group.count { it.granted } to group.size
    }

    when (page) {
        IZIN_PAGE_CORE -> {
        SkeuCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                PermissionRow(
                    title = stringResource(R.string.perm_notif_title),
                    body = stringResource(R.string.perm_notif_body),
                    granted = notificationGranted,
                    actionLabel = stringResource(R.string.perm_action_open_settings),
                    onAction = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenNotificationSettings()
                    }
                )
                PermissionRow(
                    title = stringResource(R.string.perm_battery_title),
                    body = stringResource(R.string.perm_battery_body),
                    granted = batteryUnrestricted,
                    actionLabel = stringResource(R.string.battery_status_allow_button),
                    onAction = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRequestBatteryExemption()
                    }
                )
                if (backgroundRestricted) {
                    Text(
                        stringResource(R.string.battery_restricted_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    SkeuOutlinedButton(onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenAppInfo()
                    }) { Text(stringResource(R.string.battery_restricted_button)) }
                }
            }
        }

        }
        IZIN_PAGE_OPTIONAL -> {
        SkeuCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                val dumpButton = DumpCardPolicy.button(dumpAccess)
                PermissionRow(
                    title = stringResource(R.string.perm_dump_title),
                    body = stringResource(R.string.perm_dump_body),
                    granted = dumpReady,
                    actionLabel = when (dumpButton) {
                        DumpCardButton.INSTALL -> stringResource(R.string.dump_button_install)
                        DumpCardButton.OPEN -> stringResource(R.string.dump_button_open)
                        DumpCardButton.ENABLE -> stringResource(R.string.dump_button_enable)
                        DumpCardButton.RETRY -> stringResource(R.string.dump_button_retry)
                        DumpCardButton.NONE -> null
                    },
                    onAction = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        when (dumpButton) {
                            DumpCardButton.INSTALL, DumpCardButton.OPEN -> ShizukuGrant.openShizukuOrDownload(context)
                            DumpCardButton.ENABLE, DumpCardButton.RETRY -> ShizukuGrant.enable(context)
                            DumpCardButton.NONE -> Unit
                        }
                    }
                )
                PermissionRow(
                    title = stringResource(R.string.perm_record_title),
                    body = stringResource(R.string.perm_record_body),
                    granted = recordAudioGranted,
                    actionLabel = stringResource(R.string.spectrum_perm_button),
                    onAction = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                )
                PermissionRow(
                    title = stringResource(R.string.perm_install_title),
                    body = stringResource(R.string.perm_install_body),
                    granted = installGranted,
                    actionLabel = stringResource(R.string.perm_action_open_settings),
                    onAction = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        context.openSystemScreen(
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                            } else {
                                Intent(Settings.ACTION_SECURITY_SETTINGS)
                            }
                        )
                    }
                )
            }
        }

        }
        IZIN_PAGE_AUTO -> {
        SkeuCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PermissionRow(
                    title = stringResource(R.string.perm_auto_title),
                    body = stringResource(R.string.perm_auto_body),
                    granted = autoOk,
                    actionLabel = null,
                    onAction = {}
                )
                Text(stringResource(R.string.perm_exact_alarm_note), style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        SkeuOutlinedButton(onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onOpenAppInfo()
        }) { Text(stringResource(R.string.perm_action_app_info)) }
        }
        IZIN_PAGE_ENGINE -> {
        EngineProbePage()
        }
        else -> {
            val (coreReady, coreTotal) = tierSummary(PermissionTier.CORE)
            val (optReady, optTotal) = tierSummary(PermissionTier.OPTIONAL)
            val (autoReady, autoTotal) = tierSummary(PermissionTier.AUTOMATIC)
            val primary = MaterialTheme.colorScheme.primary
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                KontrolNavTile(
                    stringResource(R.string.perm_dash_group_core),
                    pluralStringResource(R.plurals.perm_dash_summary_count, coreTotal, coreReady, coreTotal),
                    Icons.Filled.Shield,
                    if (summary.coreMissing > 0) MaterialTheme.colorScheme.error else primary,
                    compact = true
                ) { onOpenPage(IZIN_PAGE_CORE) }
                KontrolNavTile(
                    stringResource(R.string.perm_dash_group_optional),
                    pluralStringResource(R.plurals.perm_dash_summary_count, optTotal, optReady, optTotal),
                    Icons.Filled.Tune,
                    primary,
                    compact = true
                ) { onOpenPage(IZIN_PAGE_OPTIONAL) }
                KontrolNavTile(
                    stringResource(R.string.perm_dash_group_auto),
                    pluralStringResource(R.plurals.perm_dash_summary_count, autoTotal, autoReady, autoTotal),
                    Icons.Filled.CheckCircle,
                    primary,
                    compact = true
                ) { onOpenPage(IZIN_PAGE_AUTO) }
                // Batch 408: pintu ke instrumentasi mesin (uji mekanisme saat R8 aktif); statis, tanpa status langsung.
                KontrolNavTile(
                    stringResource(R.string.perm_dash_group_engine),
                    stringResource(R.string.perm_dash_engine_subtitle),
                    Icons.Filled.BugReport,
                    primary,
                    compact = true
                ) { onOpenPage(IZIN_PAGE_ENGINE) }
                // Pesan keseluruhan hanya bila ada yang perlu perhatian (semua siap = ringkasan ubin sudah cukup).
                if (overall != PermissionOverall.ALL_READY) {
                    Text(
                        stringResource(
                            if (overall == PermissionOverall.CORE_MISSING) R.string.perm_dash_overall_core else R.string.perm_dash_overall_optional
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (overall == PermissionOverall.CORE_MISSING) MaterialTheme.colorScheme.error else Color.Unspecified
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(
    title: String,
    body: String,
    granted: Boolean,
    actionLabel: String?,
    onAction: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                if (granted) Icons.Filled.CheckCircle else Icons.Filled.Close,
                contentDescription = null,
                tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 2.dp).size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold)
                Text(borealSecondaryPrefix() + body, style = MaterialTheme.typography.bodySmall) // Batch 419: `❖` Sekunder (hanya HUD)
                Text(
                    stringResource(if (granted) R.string.perm_status_granted else R.string.perm_status_missing),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        if (!granted && actionLabel != null) {
            Spacer(modifier = Modifier.height(6.dp))
            SkeuOutlinedButton(onClick = onAction) { Text(actionLabel) }
        }
    }
}

/** Batch 408: judul baris hasil uji; id -> string (urutan = `EngineProbeId`). */
private fun engineProbeTitle(id: EngineProbeId): Int = when (id) {
    EngineProbeId.R8_MODE -> R.string.engine_probe_r8_mode
    EngineProbeId.COMPONENTS -> R.string.engine_probe_components
    EngineProbeId.NAMED_CLASSES -> R.string.engine_probe_named_classes
    EngineProbeId.CONSTRUCTORS -> R.string.engine_probe_constructors
    EngineProbeId.MATH_LABELS -> R.string.engine_probe_math_labels
    EngineProbeId.MATH_CURVES -> R.string.engine_probe_math_curves
    EngineProbeId.MATH_GUARDS -> R.string.engine_probe_math_guards
    EngineProbeId.SCHEDULE -> R.string.engine_probe_schedule
    EngineProbeId.STORAGE -> R.string.engine_probe_storage
    EngineProbeId.EFFECTS -> R.string.engine_probe_effects
    EngineProbeId.EFFECTS_LIVE -> R.string.engine_probe_effects_live
    EngineProbeId.SHIZUKU -> R.string.engine_probe_shizuku
    EngineProbeId.SERVICE_STATE -> R.string.engine_probe_service_state
    EngineProbeId.RESOURCES -> R.string.engine_probe_resources
}

/**
 * Batch 408 (permintaan user: menu khusus instrumentasi mesin di tab Izin, untuk menguji kecacatan mekanisme saat R8 shrinking aktif): halaman penuh `IZIN_PAGE_ENGINE`.
 * Tombol menjalankan `EngineProbe.runAll` di `Dispatchers.IO` (Batch 413: uji Shizuku menunggu sambungan layanan sampai 8 dtk; hasil hanya di memori halaman), menampilkan ringkasan + satu baris per uji (judul, detail netral bahasa,
 * status) dan tombol salin laporan teks. Tak menyentuh service, efek aktif, atau pengaturan (Batch 413: efek uji hanya di sesi audio kosong dan dilepas lagi). Tanpa animasi, tanpa elipsis, teks membungkus.
 */
@Composable
private fun EngineProbePage() {
    val context = LocalContext.current
    val haptics = rememberAppHaptics()
    val scope = rememberCoroutineScope()
    var results by remember { mutableStateOf<List<EngineProbeResult>?>(null) }
    var running by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    SkeuCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.engine_probe_intro), style = MaterialTheme.typography.bodySmall)
            SkeuButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (!running) {
                        running = true
                        copied = false
                        scope.launch {
                            results = withContext(Dispatchers.IO) { EngineProbe.runAll(context) }
                            running = false
                        }
                    }
                },
                enabled = !running
            ) { Text(stringResource(if (running) R.string.engine_probe_running else R.string.engine_probe_run)) }
            val current = results
            if (current != null) {
                val summary = EngineProbe.summarize(current)
                Text(
                    stringResource(R.string.engine_probe_summary, summary.pass, summary.fail, summary.warn),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (summary.fail > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
                current.forEach { EngineProbeRow(it) }
                SkeuOutlinedButton(onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    val report = EngineProbe.formatReport(EngineProbe.header(context), current)
                    context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("EngineProbe", report))
                    copied = true
                }) { Text(stringResource(R.string.engine_probe_copy)) }
                if (copied) Text(stringResource(R.string.engine_probe_copied), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun EngineProbeRow(result: EngineProbeResult) {
    val scheme = MaterialTheme.colorScheme
    val color = when (result.status) {
        EngineProbeStatus.PASS -> scheme.primary
        EngineProbeStatus.FAIL -> scheme.error
        EngineProbeStatus.WARN -> scheme.tertiary
        EngineProbeStatus.INFO -> scheme.onSurfaceVariant
    }
    val icon = when (result.status) {
        EngineProbeStatus.PASS -> Icons.Filled.CheckCircle
        EngineProbeStatus.FAIL -> Icons.Filled.Close
        EngineProbeStatus.WARN -> Icons.Filled.Warning
        EngineProbeStatus.INFO -> Icons.Filled.Info
    }
    val statusLabel = stringResource(
        when (result.status) {
            EngineProbeStatus.PASS -> R.string.engine_probe_status_pass
            EngineProbeStatus.FAIL -> R.string.engine_probe_status_fail
            EngineProbeStatus.WARN -> R.string.engine_probe_status_warn
            EngineProbeStatus.INFO -> R.string.engine_probe_status_info
        }
    )
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.padding(top = 2.dp).size(18.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(engineProbeTitle(result.id)), fontWeight = FontWeight.Bold)
            Text(result.detail, style = MaterialTheme.typography.bodySmall)
            Text(statusLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = color, modifier = Modifier.padding(top = 2.dp))
        }
    }
}
