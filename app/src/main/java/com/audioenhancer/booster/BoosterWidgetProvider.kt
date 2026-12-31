package com.audioenhancer.booster

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat

/**
 * Widget home screen: status (Aktif/Nonaktif) + toggle sekali tap, TANPA buka app sama
 * sekali. Beda dari App Shortcuts (v1.42) yang cuma jalan pintas buka MainActivity —
 * widget ini beneran interaktif langsung dari home screen.
 *
 * Status di-refresh UTAMA dari SATU titik push: AudioEnhancerService manggil refreshAll()
 * tiap `isRunning` berubah (bukan didup-duplikasi di tiap entry point start/stop —
 * semuanya udah lewat AudioEnhancerService.requestStart()/requestStop(), jadi satu hook
 * di situ otomatis nutup semua jalur: MainActivity, BootReceiver, QS Tile, App Shortcut,
 * dan widget ini sendiri). Batch 131: `updatePeriodMillis` di `widget_booster_info.xml`
 * SEKARANG diaktifkan (30 menit, lantai native OS) sebagai jalur KEDUA — murni jaring
 * pengaman TERAKHIR untuk tampilan pasif kalau widget tak pernah disentuh & shade/app tak
 * pernah dibuka; `onUpdate()` di bawah cuma re-render dari `isRunning` TERKINI (fungsi
 * sama dengan refreshAll()), jadi aman idempoten ditumpuk dengan jalur push, 0 duplikasi
 * state. Tap toggle (`onReceive` di bawah) TIDAK PERNAH baca teks widget ini untuk
 * memutuskan start/stop — selalu baca `AudioEnhancerService.isRunning` langsung, jadi
 * 0 salah aksi walau tampilan sempat basi di antara dua refresh.
 *
 * Batch 214: panel diisi bar equalizer DEKORATIF (`widget_eq`, vektor ditint `setColorFilter`: redup saat Nonaktif,
 * menyala saat Aktif) + halo cincin di knob Aktif; bukan level audio nyata (tak ada data yang dibaca).
 *
 * Batch 213 (revisi B212, Neumorphism burgundy): KNOB (`widget_knob`, ImageView) DAN PANEL teks (`widget_panel`,
 * background) sama-sama ganti drawable tiap state — Nonaktif = timbul, Aktif = cekung + ikon menyala + warna teks
 * status ikut. B212 salah: panel ikut background pelat sehingga cekung terus. Knob = ImageView ber-drawable
 * intrinsic 56dp (`adjustViewBounds`) supaya diskalakan seragam di widget pendek. INSET: padding root 8dp + ruang
 * bayangan di drawable, radius pelat = radius sistem peluncur di Android 12+ (`values-v31`). Logika toggle/refresh
 * TIDAK berubah. Content description knob statis lama dihapus (dulu selalu "Nonaktif"); TalkBack membaca teks.
 */
class BoosterWidgetProvider : AppWidgetProvider() {

    companion object {
        private const val ACTION_TOGGLE = "com.audioenhancer.booster.WIDGET_TOGGLE"
        private const val EQ_MIN_WIDTH_DP = 260
        private const val SHORT_HEIGHT_DP = 60
        private const val TALL_HEIGHT_DP = 90
        private const val STATUS_SMALL_SP = 12f
        private const val STATUS_NORMAL_SP = 13f
        private const val STATUS_LARGE_SP = 16f

        /** Dipanggil dari AudioEnhancerService tiap isRunning berubah. Aman dipanggil
         *  walau belum ada widget yang dipasang user (getAppWidgetIds balikin array kosong). */
        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, BoosterWidgetProvider::class.java))
            if (ids.isNotEmpty()) updateWidgets(context, manager, ids)
        }

        private fun updateWidgets(context: Context, manager: AppWidgetManager, ids: IntArray) {
            val running = AudioEnhancerService.isRunning
            val skin = WidgetSkin.fromKey(PrefsHelper.getWidgetSkin(context))
            val toggleIntent = Intent(context, BoosterWidgetProvider::class.java).apply { action = ACTION_TOGGLE }
            for (id in ids) {
                val views = RemoteViews(context.packageName, R.layout.widget_booster)
                views.setInt(R.id.widget_root, "setBackgroundResource", skin.background)
                applySize(views, manager.getAppWidgetOptions(id))
                views.setTextViewText(
                    R.id.widget_status_text,
                    context.getString(if (running) R.string.qs_tile_subtitle_on else R.string.qs_tile_subtitle_off)
                )
                views.setImageViewResource(
                    R.id.widget_knob,
                    if (running) skin.knobOn else skin.knobOff
                )
                views.setInt(
                    R.id.widget_panel,
                    "setBackgroundResource",
                    if (running) skin.panelOn else skin.panelOff
                )
                views.setInt(
                    R.id.widget_eq,
                    "setColorFilter",
                    ContextCompat.getColor(context, if (running) skin.eqOn else skin.eqOff)
                )
                views.setTextColor(
                    R.id.widget_status_text,
                    ContextCompat.getColor(
                        context,
                        if (running) skin.textOn else skin.textOff
                    )
                )
                val togglePending = PendingIntent.getBroadcast(
                    context, id, toggleIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, togglePending)
                manager.updateAppWidget(id, views)
            }
        }

        /** Batch 439: isi mengikuti ukuran nyata widget dalam dp (sudah memperhitungkan DPI/"ukuran tampilan" perangkat).
         *  Potret: lebar = MIN_WIDTH, tinggi = MAX_HEIGHT. Nilai 0 = launcher belum memberi ukuran -> bawaan layout. */
        private fun applySize(views: RemoteViews, options: Bundle) {
            val widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
            val heightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT)
            val narrow = widthDp in 1 until EQ_MIN_WIDTH_DP
            val statusSp = when {
                narrow || heightDp in 1 until SHORT_HEIGHT_DP -> STATUS_SMALL_SP
                heightDp >= TALL_HEIGHT_DP -> STATUS_LARGE_SP
                else -> STATUS_NORMAL_SP
            }
            views.setTextViewTextSize(R.id.widget_status_text, TypedValue.COMPLEX_UNIT_SP, statusSp)
            views.setViewVisibility(R.id.widget_eq, if (narrow) View.GONE else View.VISIBLE)
        }
    }

    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        updateWidgets(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE) {
            if (AudioEnhancerService.isRunning) AudioEnhancerService.requestStop(context)
            else AudioEnhancerService.requestStart(context)
            // Sengaja TIDAK refreshAll() di sini — isRunning baru beneran kepakai begitu
            // onStartCommand() service kelar jalan (async), dan itu udah manggil
            // refreshAll() sendiri. Manggil di sini juga cuma nampilin state LAMA
            // (belum keupdate) buat sepersekian detik doang, gak ada gunanya.
        }
    }
}
