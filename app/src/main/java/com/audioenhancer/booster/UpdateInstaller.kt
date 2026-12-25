package com.audioenhancer.booster

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.util.Log
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okio.buffer
import okio.sink
import okio.source

/**
 * Pemasang pembaruan lewat sesi `PackageInstaller`. Android 12+ memperbarui diri tanpa dialog (`USER_ACTION_NOT_REQUIRED`);
 * bila sistem tetap meminta konfirmasi (Android lama, izin sumber belum ada, kebijakan vendor), dialognya dibuka sebagai cadangan.
 */
internal object UpdateInstaller {
    private const val TAG = "UpdateInstall"

    private val failure = MutableStateFlow(false)
    val failed: StateFlow<Boolean> = failure.asStateFlow()

    fun consumeFailure() {
        failure.value = false
    }

    fun reportFailure() {
        failure.value = true
    }

    fun canInstallSilently(context: Context): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && context.packageManager.canRequestPackageInstalls()

    /** true = sesi sudah diserahkan ke sistem; hasil akhirnya datang ke [UpdateInstallReceiver]. */
    suspend fun install(context: Context, apk: File): Boolean = withContext(Dispatchers.IO) {
        val app = context.applicationContext
        val installer = app.packageManager.packageInstaller
        var sessionId = -1
        try {
            installer.mySessions.forEach { old -> runCatching { installer.abandonSession(old.sessionId) } }
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            params.setAppPackageName(app.packageName)
            params.setSize(apk.length())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
            }
            sessionId = installer.createSession(params)
            installer.openSession(sessionId).use { session ->
                session.openWrite("update.apk", 0L, apk.length()).use { out ->
                    val sink = out.sink().buffer()
                    apk.source().use { sink.writeAll(it) }
                    sink.flush()
                    session.fsync(out)
                }
                val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
                val result = PendingIntent.getBroadcast(app, sessionId, Intent(app, UpdateInstallReceiver::class.java), flags)
                session.commit(result.intentSender)
            }
            true
        } catch (e: Exception) {
            Log.w(TAG, "sesi pemasangan gagal", e)
            if (sessionId >= 0) runCatching { installer.abandonSession(sessionId) }
            false
        }
    }
}

/** Penerima hasil sesi pemasangan (tidak diekspor). */
class UpdateInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_SUCCESS, PackageInstaller.STATUS_FAILURE_ABORTED -> Unit
            PackageInstaller.STATUS_PENDING_USER_ACTION -> confirm(context, intent)
            else -> {
                Log.w("UpdateInstall", "gagal: status=$status ${intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()}")
                UpdateInstaller.reportFailure()
            }
        }
    }

    private fun confirm(context: Context, intent: Intent) {
        val prompt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_INTENT)
        }
        try {
            checkNotNull(prompt)
            context.startActivity(prompt.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            Log.w("UpdateInstall", "membuka konfirmasi gagal", e)
            UpdateInstaller.reportFailure()
        }
    }
}
