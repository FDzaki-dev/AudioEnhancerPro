package com.audioenhancer.booster

import android.content.Context

/** Penyimpanan kecil untuk status onboarding & preferensi ringan lain. */
object PrefsHelper {
    private const val PREFS_NAME = "audio_enhancer_prefs"
    private const val KEY_ONBOARDING_DONE = "onboarding_done"
    private const val KEY_BASS = "bass_strength"
    private const val KEY_VIRTUALIZER = "virtualizer_strength"
    private const val KEY_LOUDNESS = "loudness_gain"
    private const val KEY_COMPRESSOR_AMOUNT = "compressor_amount" // Batch 121, Fase 8 ROI #4
    private const val KEY_VOCAL_FOCUS = "vocal_focus" // Batch 209
    const val VOCAL_FOCUS_DEFAULT = 50 // Batch 209
    private const val KEY_CLARITY = "clarity" // Batch 282
    const val CLARITY_DEFAULT = 0 // Batch 282
    private const val KEY_OUTPUT_GAIN = "output_gain_db" // Batch 340
    const val OUTPUT_GAIN_DEFAULT = 0 // Batch 340: 0 dB = mati, perilaku persis B339
    // Batch 340: batas atas slider Gain Keluaran (dB), satu sumber untuk UI dan service. Batch 342: 12 -> 24 (uji telinga user: +12 dB masih kurang keras);
    // nilai tersimpan 0..12 tetap berarti sama. Batch 343: 24 -> 30 (pembatas per band `OutputGainGuard` membuat kekerasan di ujung atas
    // lebih bersih; nilai tersimpan 0..24 tetap berarti sama).
    const val OUTPUT_GAIN_MAX_DB = 30
    // Batch 122 (Fase 8 ROI #5 "Auto-profile per output device"): KEY_AUTO_PROFILE_ROUTE_PREFIX
    // + kategori (lihat AudioEnhancerService.ROUTE_CATEGORY_*) = 1 key per kategori, value =
    // nama CustomPreset ATAU tidak ada key sama sekali (= "Tidak ada"/belum diatur).
    private const val KEY_AUTO_PROFILE_ENABLED = "auto_profile_enabled"
    private const val KEY_AUTO_PROFILE_ROUTE_PREFIX = "auto_profile_route_"
    // Batch 134 (Fase 8 ROI #7 "Scheduler"): jadwal harian nyala/mati, menit-dalam-hari (0..1439).
    private const val KEY_SCHEDULE_ENABLED = "schedule_enabled"
    private const val KEY_SCHEDULE_START_MIN = "schedule_start_min"
    private const val KEY_SCHEDULE_STOP_MIN = "schedule_stop_min"
    private const val KEY_SCHEDULE_PRESET = "schedule_preset"
    private const val KEY_SCHEDULE_DAYS = "schedule_days"
    private const val KEY_STATS_TOTAL_MS = "stats_total_ms" // Batch 154 (Fase 9 M5)
    private const val KEY_STATS_START_COUNT = "stats_start_count"
    private const val KEY_STATS_PRESET_COUNTS = "stats_preset_counts"
    private const val STATS_PRESET_MAX_ENTRIES = 50
    private const val KEY_ACTIVE_PRESET = "active_preset"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_DYNAMIC_COLOR = "use_dynamic_color"
    private const val KEY_CUSTOM_PRESETS = "custom_presets_json"
    private const val KEY_LAST_SEEN_CRASH = "last_seen_crash_ts"
    private const val KEY_USER_WANTS_RUNNING = "user_wants_running"
    private const val KEY_APP_THEME_STYLE = "app_theme_style"
    private const val KEY_AURORA_PHASE_MASK = "aurora_phase_mask" // Batch 421: fase warna Aurora yang dipakai (bitmask 4 bit; 1 bit = terkunci)
    private const val KEY_LAST_MAIN_TAB = "last_main_tab" // Batch 407
    private const val KEY_LAST_SETTINGS_TAB = "last_settings_tab" // Batch 407
    // Batch 97: revert eksplisit user — layar utama BALIK ke 1 Column vertikal (pra-Batch
    // 94) sebagai DEFAULT. Struktur tab horizontal (TabRow+HorizontalPager, Batch 94-96)
    // TETAP ADA di kode (tidak dihapus), sekarang jadi opsi custom opt-in di SettingsScreen.kt.
    // Default false = vertikal, supaya user existing (upgrade dari Batch 96) otomatis balik
    // ke vertikal tanpa migrasi apa pun — key baru, absen = false, sesuai semantik "revert total".
    private const val KEY_HORIZONTAL_TAB_LAYOUT = "use_horizontal_tab_layout"

    /** 0 = ikut sistem, 1 = terang, 2 = gelap. */
    const val THEME_MODE_SYSTEM = 0
    const val THEME_MODE_LIGHT = 1
    const val THEME_MODE_DARK = 2

    /** Batch 36: pilihan SISTEM DESAIN (bukan terang/gelap — app tetap dark-only sejak
     *  Batch 31). "amoled_glass" = existing (Batch 33-35), "radical_skeuo" = guide baru
     *  `compose-skeuomorphism-radical-literal-dark-readability-performance-final.md`.
     *  Disimpan String (bukan enum langsung) biar aman kalau enum `AppThemeStyle`
     *  (Theme.kt) di-refactor/tambah varian di masa depan — mapping String->enum ada
     *  di `MainActivity.kt`.
     *  Batch 38: tambah varian ke-3 `APP_THEME_SKEUOMORPHISM` — Skeuomorphism dark-mode
     *  ASLI (bevel/shadow/tekstur fisik realistis), independen dari 2 varian glass di
     *  atas. Const lama TIDAK diganti (persistence key user existing tetap valid).
     *  Batch 43: tambah varian ke-4 `APP_THEME_STUDIO_EQ` — "Studio Equalizer",
     *  neumorphism soft-UI (palet abu-abu studio gelap + aksen neon-lime), independen
     *  dari 3 varian di atas. Const lama tetap TIDAK diganti.
     *  Batch 111: tambah varian ke-5 `APP_THEME_SERENE_M3` — genuine Material 3,
     *  typography+shape+aksen "calm" zero baseline dishare dari 4 varian di atas.
     *  Const lama tetap TIDAK diganti.
     *  Batch 176: tambah varian ke-6 `APP_THEME_OLD_MONEY` — serif klasik + burgundy/emas antik. */
    const val APP_THEME_AMOLED_GLASS = "amoled_glass"
    const val APP_THEME_RADICAL_SKEUO = "radical_skeuo"
    const val APP_THEME_SKEUOMORPHISM = "skeuomorphism"
    const val APP_THEME_STUDIO_EQ = "studio_eq"
    const val APP_THEME_SERENE_M3 = "serene_m3"
    const val APP_THEME_OLD_MONEY = "old_money"
    const val APP_THEME_SPACE = "space" // Batch 324: varian ke-7 (luar angkasa)
    const val APP_THEME_AURORA_BOREALIS = "aurora_borealis" // Batch 390: varian ke-8 (Aurora Borealis, biru-malam + zamrud/sian)
    const val APP_THEME_RETRO_HARDWARE = "retro_hardware"
    const val APP_THEME_SYNTHWAVE_NOIR = "synthwave_noir" // Batch 473: varian ke-9
    const val APP_THEME_SUBZERO_CARTOGRAPHY = "subzero_cartography" // Batch 478: varian ke-10

    fun getRetroPreset(context: Context): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString("retro_screen_preset", null)

    fun setRetroPreset(context: Context, preset: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString("retro_screen_preset", preset).apply()
    }

    fun getWidgetSkin(context: Context): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString("widget_skin", null)

    fun setWidgetSkin(context: Context, key: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString("widget_skin", key).apply()
    }

    fun isOnboardingDone(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ONBOARDING_DONE, false)
    }

    fun setOnboardingDone(context: Context, done: Boolean = true) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()
    }

    // --- Pengaturan efek audio: disimpan supaya tidak reset saat app ditutup / HP reboot ---
    fun getBass(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(KEY_BASS, 500)

    fun setBass(context: Context, value: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putInt(KEY_BASS, value).apply()
    }

    fun getVirtualizer(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(KEY_VIRTUALIZER, 500)

    fun setVirtualizer(context: Context, value: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putInt(KEY_VIRTUALIZER, value).apply()
    }

    fun getLoudness(context: Context): Float =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getFloat(KEY_LOUDNESS, 0f)

    fun setLoudness(context: Context, value: Float) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putFloat(KEY_LOUDNESS, value).apply()
    }

    // Batch 121 (Fase 8 ROI #4 "Compressor"): 0..100, default 0 = mati/bypass (lihat
    // AudioEnhancerService.setCompressorAmount()).
    fun getCompressorAmount(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(KEY_COMPRESSOR_AMOUNT, 0)

    fun setCompressorAmount(context: Context, value: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putInt(KEY_COMPRESSOR_AMOUNT, value).apply()
    }

    // Batch 209 (request user: slider "Vocal Focus"): 0..100, default 50 = keseimbangan Batch 208
    // (Batch 262: makeup band bass +16 dB / treble +10 dB / vokal +13 dB berambang -25 dB di Compressor 100%). Hanya berefek saat
    // Compressor > 0 (lihat AudioEnhancerService.setVocalFocus() & CompressorCurve).
    fun getVocalFocus(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(KEY_VOCAL_FOCUS, VOCAL_FOCUS_DEFAULT)

    fun setVocalFocus(context: Context, value: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putInt(KEY_VOCAL_FOCUS, value).apply()
    }

    // Batch 282 (request user: slider/preset khusus Clarity): 0..100, default 0 = mati/bypass. Berefek TANPA Compressor
    // (lihat AudioEnhancerService.setClarity() & ClarityCurve).
    fun getClarity(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(KEY_CLARITY, CLARITY_DEFAULT)

    fun setClarity(context: Context, value: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putInt(KEY_CLARITY, value).apply()
    }

    // Batch 340 (request user: "biar gak perlu slide volume device sampai mentok"): Gain Keluaran 0..OUTPUT_GAIN_MAX_DB dB (bilangan bulat),
    // default 0 = mati. Ditulis ke tahap input DynamicsProcessing, SEBELUM kompresor dan limiter -1 dBFS (lihat AudioEnhancerService.setOutputGain()).
    fun getOutputGain(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(KEY_OUTPUT_GAIN, OUTPUT_GAIN_DEFAULT)

    fun setOutputGain(context: Context, value: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putInt(KEY_OUTPUT_GAIN, value).apply()
    }

    // Batch 336 (request user: pilih "Batch penghemat" dari audit baterai B334): bypass idle, opt-in, default MATI (perilaku lama =
    // kelima efek mixer selalu menyala). Aktif = efek dibiarkan mati selama semua pengaturan netral (lihat `IdleBypassPolicy`).
    // Kunci publik: service memantau perubahannya lewat `registerChangeListener` supaya saklar Pengaturan berlaku langsung.
    const val IDLE_BYPASS_KEY = "idle_bypass"

    // Batch 425 (permintaan user): saklar "Sembunyikan dari Recents". Default NYALA = perilaku B171 lama.
    private const val KEY_HIDE_FROM_RECENTS = "hide_from_recents"

    fun getHideFromRecents(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_HIDE_FROM_RECENTS, true)

    fun setHideFromRecents(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(KEY_HIDE_FROM_RECENTS, enabled).apply()
    }

    // Batch 484: perekam log debug tetap hidup di latar belakang (opt-in, bawaan mati demi baterai).
    fun getLogRingBackground(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean("log_ring_background", false)

    fun setLogRingBackground(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean("log_ring_background", enabled).apply()
    }

    fun getIdleBypass(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(IDLE_BYPASS_KEY, false)

    fun setIdleBypass(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(IDLE_BYPASS_KEY, enabled).apply()
    }

    /** Pemanggil WAJIB menyimpan [listener] di field (SharedPreferences hanya memegang referensi lemah) dan melepasnya lewat [unregisterChangeListener]. */
    fun registerChangeListener(context: Context, listener: android.content.SharedPreferences.OnSharedPreferenceChangeListener) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterChangeListener(context: Context, listener: android.content.SharedPreferences.OnSharedPreferenceChangeListener) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).unregisterOnSharedPreferenceChangeListener(listener)
    }

    // Batch 122 (Fase 8 ROI #5 "Auto-profile per output device"): opt-in, default MATI —
    // fitur ini mengubah Bass/Virtualizer/Loudness/EQ user TANPA sentuhan tangan (dipicu
    // ganti output audio), jadi TIDAK boleh aktif diam-diam tanpa persetujuan eksplisit
    // (beda dari fitur lain di file ini yang aman default-on karena cuma efek 1 slider).
    fun getAutoProfileEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_AUTO_PROFILE_ENABLED, false)

    fun setAutoProfileEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(KEY_AUTO_PROFILE_ENABLED, enabled).apply()
    }

    /** Null = belum diatur ("Tidak ada" di UI) ATAU preset yang tersimpan di sini sudah
     *  DIHAPUS user lewat layar utama (BoosterScreen.kt) — `AudioEnhancerService.
     *  applyCustomPresetByName()` sengaja no-op aman kalau nama sudah tidak ada, jadi
     *  TIDAK perlu logic cleanup tambahan di sini saat preset dihapus. */
    fun getAutoProfileForRoute(context: Context, category: String): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_AUTO_PROFILE_ROUTE_PREFIX + category, null)

    fun setAutoProfileForRoute(context: Context, category: String, presetName: String?) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (presetName == null) prefs.edit().remove(KEY_AUTO_PROFILE_ROUTE_PREFIX + category).apply()
        else prefs.edit().putString(KEY_AUTO_PROFILE_ROUTE_PREFIX + category, presetName).apply()
    }

    // Batch 134 (Scheduler harian, `ScheduleWorker.kt`): opt-in, default MATI — menyalakan/
    // mematikan Boomly TANPA sentuhan user butuh persetujuan eksplisit. Default jam hanya
    // nilai awal tampilan picker (tidak berlaku sebelum toggle dinyalakan user).
    const val SCHEDULE_DEFAULT_START_MIN = 7 * 60
    const val SCHEDULE_DEFAULT_STOP_MIN = 22 * 60

    fun getScheduleEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_SCHEDULE_ENABLED, false)

    fun setScheduleEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(KEY_SCHEDULE_ENABLED, enabled).apply()
    }

    fun getScheduleStartMinutes(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_SCHEDULE_START_MIN, SCHEDULE_DEFAULT_START_MIN).coerceIn(0, 1439)

    fun setScheduleStartMinutes(context: Context, minutes: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putInt(KEY_SCHEDULE_START_MIN, minutes.coerceIn(0, 1439)).apply()
    }

    fun getScheduleStopMinutes(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_SCHEDULE_STOP_MIN, SCHEDULE_DEFAULT_STOP_MIN).coerceIn(0, 1439)

    fun setScheduleStopMinutes(context: Context, minutes: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putInt(KEY_SCHEDULE_STOP_MIN, minutes.coerceIn(0, 1439)).apply()
    }

    /** Batch 207: hari aktif jadwal sebagai bitmask — bit 0 = Minggu .. bit 6 = Sabtu (= `Calendar.DAY_OF_WEEK - 1`).
     *  Default = semua hari (perilaku jadwal harian lama; user lama tak perlu migrasi). Nilai 0 / di luar 7 bit
     *  (prefs rusak) dibaca sebagai semua hari, supaya jadwal tak pernah "mati diam-diam" tanpa hari. */
    const val SCHEDULE_ALL_DAYS = 0x7F

    fun getScheduleDays(context: Context): Int {
        val mask = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_SCHEDULE_DAYS, SCHEDULE_ALL_DAYS) and SCHEDULE_ALL_DAYS
        return if (mask == 0) SCHEDULE_ALL_DAYS else mask
    }

    fun setScheduleDays(context: Context, mask: Int) {
        val safe = (mask and SCHEDULE_ALL_DAYS).let { if (it == 0) SCHEDULE_ALL_DAYS else it }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putInt(KEY_SCHEDULE_DAYS, safe).apply()
    }

    /** Batch 151: nama preset custom yang diterapkan saat JADWAL menyalakan Boomly (null =
     *  tidak ada, setelan terakhir dipakai seperti sebelumnya). Nama bisa basi kalau preset
     *  dihapus user — `applyCustomPresetToPrefs()` no-op aman (return false). */
    fun getSchedulePreset(context: Context): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_SCHEDULE_PRESET, null)

    fun setSchedulePreset(context: Context, presetName: String?) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (presetName == null) prefs.edit().remove(KEY_SCHEDULE_PRESET).apply()
        else prefs.edit().putString(KEY_SCHEDULE_PRESET, presetName).apply()
    }

    /** Batch 151: tulis nilai preset custom [name] ke prefs (Bass/Virtualizer/Loudness/EQ +
     *  preset aktif) — dipakai `ScheduleWorker` SEBELUM `requestStart()`: Service yang baru
     *  hidup membaca nilai ini lewat `restoreSavedSettings()` (jalur start normal, 0 jalur
     *  apply baru). Aturan EQ SAMA `AudioEnhancerService.applyCustomPresetByName()`:
     *  `eqBands` kosong (preset lama) = EQ manual TIDAK disentuh. Return false kalau
     *  preset tidak ditemukan (prefs tidak diubah sama sekali). */
    fun applyCustomPresetToPrefs(context: Context, name: String): Boolean {
        val preset = getCustomPresets(context).firstOrNull { it.name == name } ?: return false
        setBass(context, preset.bass.toInt())
        setVirtualizer(context, preset.virtualizer.toInt())
        setLoudness(context, preset.loudness)
        preset.eqBands.forEachIndexed { band, mb -> setEqualizerBandLevel(context, band, mb) }
        setActivePreset(context, preset.name)
        return true
    }

    // --- Preset aktif: supaya chip preset yang terpilih tidak hilang saat app dibuka ulang ---
    fun getActivePreset(context: Context): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_ACTIVE_PRESET, null)

    fun setActivePreset(context: Context, label: String?) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val previous = prefs.getString(KEY_ACTIVE_PRESET, null)
        prefs.edit().putString(KEY_ACTIVE_PRESET, label).apply()
        // Batch 154: statistik "preset terpopuler" — hanya saat preset BERGANTI ke label lain
        // (tap ulang preset yang sama / null = manual tidak dihitung).
        if (label != null && label != previous) bumpPresetCount(context, label)
    }

    // --- Batch 154 (Fase 8 E "Analytics lokal", Fase 9 M5): statistik pemakaian 100% on-device ---
    fun getUsageTotalMs(context: Context): Long =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getLong(KEY_STATS_TOTAL_MS, 0L)

    fun getUsageStartCount(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(KEY_STATS_START_COUNT, 0)

    /** Dipanggil Service saat sesi aktif BARU benar-benar mulai (bukan tiap onStartCommand). */
    fun addUsageStart(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_STATS_START_COUNT, prefs.getInt(KEY_STATS_START_COUNT, 0) + 1).apply()
    }

    /** Dipanggil Service saat sesi aktif berakhir (stop / destroy). Durasi <= 0 diabaikan. */
    fun addUsageDuration(context: Context, durationMs: Long) {
        if (durationMs <= 0L) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putLong(KEY_STATS_TOTAL_MS, prefs.getLong(KEY_STATS_TOTAL_MS, 0L) + durationMs).apply()
    }

    /** Preset dengan hitungan tertinggi (nama, jumlah), atau null kalau belum ada / data rusak.
     *  Seri: urutan pertama ditemukan menang. */
    fun getTopPreset(context: Context): Pair<String, Int>? {
        val json = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_STATS_PRESET_COUNTS, null) ?: return null
        return try {
            val obj = org.json.JSONObject(json)
            var best: Pair<String, Int>? = null
            val keys = obj.keys()
            while (keys.hasNext()) {
                val name = keys.next()
                val count = obj.optInt(name, 0)
                val currentBest = best
                if (count > 0 && (currentBest == null || count > currentBest.second)) best = Pair(name, count)
            }
            best
        } catch (_: org.json.JSONException) {
            null
        }
    }

    private fun bumpPresetCount(context: Context, label: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val obj = try {
            org.json.JSONObject(prefs.getString(KEY_STATS_PRESET_COUNTS, null) ?: "{}")
        } catch (_: org.json.JSONException) {
            org.json.JSONObject() // data rusak = mulai dari kosong, bukan crash
        }
        obj.put(label, obj.optInt(label, 0) + 1)
        // Batas kecil supaya JSON tidak tumbuh tanpa batas (nama preset dibuat/dihapus user):
        // buang entri dengan hitungan terendah.
        while (obj.length() > STATS_PRESET_MAX_ENTRIES) {
            var lowestName: String? = null
            var lowestCount = Int.MAX_VALUE
            val keys = obj.keys()
            while (keys.hasNext()) {
                val name = keys.next()
                val count = obj.optInt(name, 0)
                if (name != label && count < lowestCount) { lowestName = name; lowestCount = count }
            }
            if (lowestName == null) break
            obj.remove(lowestName)
        }
        prefs.edit().putString(KEY_STATS_PRESET_COUNTS, obj.toString()).apply()
    }

    /** Hapus SEMUA statistik pemakaian (total waktu, jumlah nyala, hitungan preset). */
    fun resetUsageStats(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .remove(KEY_STATS_TOTAL_MS).remove(KEY_STATS_START_COUNT).remove(KEY_STATS_PRESET_COUNTS).apply()
    }

    // --- Mode tema manual: override system theme kalau user memilih terang/gelap secara eksplisit ---
    fun getThemeMode(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(KEY_THEME_MODE, THEME_MODE_SYSTEM)

    fun setThemeMode(context: Context, mode: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putInt(KEY_THEME_MODE, mode).apply()
    }

    // --- Batch 36: switch sistem desain (AMOLED Glass <-> Radical Literal
    // Skeuomorphism) — default APP_THEME_AMOLED_GLASS supaya user lama TIDAK berubah
    // tampilannya kalau belum pernah sentuh switch baru ini. ---
    fun getAppThemeStyle(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_APP_THEME_STYLE, APP_THEME_AMOLED_GLASS) ?: APP_THEME_AMOLED_GLASS

    fun setAppThemeStyle(context: Context, style: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_APP_THEME_STYLE, style).apply()
    }

    // --- Batch 421: pilihan manual fase warna Aurora Borealis. Bitmask 4 bit (bit n = Fase n): semua menyala (default) = berganti di 4 fase; tepat 1 bit = TERKUNCI di fase itu;
    // beberapa bit = berganti hanya di antara fase terpilih. Nilai kosong/rusak dinormalkan ke semua fase (`BorealPhaseMask.normalize`). ---
    fun getAuroraPhaseMask(context: Context): Int =
        BorealPhaseMask.normalize(
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(KEY_AURORA_PHASE_MASK, BorealPhaseMask.ALL)
        )

    fun setAuroraPhaseMask(context: Context, mask: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putInt(KEY_AURORA_PHASE_MASK, BorealPhaseMask.normalize(mask)).apply()
    }

    // --- Batch 97: mode navigasi layar utama (BoosterScreen.kt) — opsi custom di
    // SettingsScreen.kt. false = 1 scroll vertikal (revert ke pra-Batch 94),
    // true (default sejak Batch 451; pilihan yang sudah tersimpan tetap dipakai) = tab horizontal-scrollable (Kontrol/Tampilan/Bantuan, TabRow+HorizontalPager,
    // implementasi Batch 94-96 dipertahankan 1:1 di baliknya). ---
    fun getUseHorizontalTabLayout(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_HORIZONTAL_TAB_LAYOUT, true)

    fun setUseHorizontalTabLayout(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_HORIZONTAL_TAB_LAYOUT, enabled).apply()
    }

    // --- Equalizer per-band: tiap pita frekuensi disimpan terpisah, dipulihkan tiap service dibuat ulang ---
    fun getEqualizerBandLevel(context: Context, band: Int, default: Int): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt("eq_band_$band", default)

    fun setEqualizerBandLevel(context: Context, band: Int, value: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putInt("eq_band_$band", value).apply()
    }

    // --- Batch 437: tampil/sembunyikan isi kartu Spectrum Visualizer (bawaan tampil) ---
    fun getShowSpectrum(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean("show_spectrum", true)

    fun setShowSpectrum(context: Context, show: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean("show_spectrum", show).apply()
    }

    // --- Dynamic color (Material You): opt-in, default false supaya identitas visual app terjaga ---
    fun getUseDynamicColor(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_DYNAMIC_COLOR, false)

    fun setUseDynamicColor(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
    }

    /** Preset yang disimpan user sendiri (di luar 4 preset bawaan) — nama harus unik,
     *  simpan ulang dengan nama sama akan menimpa yang lama.
     *  Batch 63 (roadmap Fase 0 #7, audit Gap #16): `eqBands` baru — snapshot level tiap
     *  pita equalizer SAAT preset disimpan (index list = index band, mB). Default
     *  `emptyList()` demi BACKWARD COMPAT: preset lama yang disimpan SEBELUM Batch 63 tidak
     *  punya field ini di JSON tersimpan → `getCustomPresets()` di bawah otomatis isi
     *  `emptyList()` kalau key JSON "eqBands" tidak ada (bukan crash). `applyCustomPreset()`
     *  di `BoosterScreen.kt` SENGAJA membedakan `emptyList()` (preset lama, EQ TIDAK
     *  disentuh — perilaku asli sebelum batch ini) vs list terisi (preset baru, EQ
     *  DITERAPKAN) — supaya preset lama yang sudah tersimpan user tidak tiba-tiba
     *  "kehilangan" EQ manual mereka pas preset itu di-apply ulang. */
    data class CustomPreset(
        val name: String,
        val bass: Float,
        val virtualizer: Float,
        val loudness: Float,
        val eqBands: List<Int> = emptyList()
    )

    fun getCustomPresets(context: Context): List<CustomPreset> {
        val json = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CUSTOM_PRESETS, null) ?: return emptyList()
        return try {
            val arr = org.json.JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                // Batch 63: "eqBands" bisa TIDAK ADA di JSON preset lama (disimpan sebelum
                // field ini ditambahkan) — optJSONArray return null dengan aman, bukan
                // exception, beda dari getJSONArray yang akan gagal & bikin SELURUH preset
                // (bukan cuma bagian eqBands-nya) ikut lenyap lewat catch generic di bawah.
                val eqArr = obj.optJSONArray("eqBands")
                val eqBands = if (eqArr != null) (0 until eqArr.length()).map { j -> eqArr.getInt(j) } else emptyList()
                CustomPreset(
                    obj.getString("name"),
                    obj.getDouble("bass").toFloat(),
                    obj.getDouble("virtualizer").toFloat(),
                    obj.getDouble("loudness").toFloat(),
                    eqBands
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    /** Batch 284 (Fase 3 polish): mengembalikan `true` bila preset benar-benar tertulis ke penyimpanan, `false` bila gagal
     *  (mis. penyimpanan HP penuh) agar UI bisa memberi tahu user. Sebelumnya tulis `apply()` (async) gagal tanpa jejak
     *  dan UI tetap menampilkan "disimpan". Gagal tulis di SharedPreferences tetap mengubah salinan di memori, jadi
     *  daftar lama ditulis ulang (best-effort) supaya memori tidak menyimpan preset yang tak pernah sampai ke disk. */
    fun addCustomPreset(context: Context, preset: CustomPreset): Boolean {
        val previous = getCustomPresets(context)
        // nama sama -> timpa, bukan duplikat
        val saved = saveCustomPresets(context, previous.filterNot { it.name == preset.name } + preset)
        if (!saved) saveCustomPresets(context, previous)
        return saved
    }

    fun deleteCustomPreset(context: Context, name: String) {
        saveCustomPresets(context, getCustomPresets(context).filterNot { it.name == name })
    }

    // Batch 284: commit() SENGAJA sinkron — hanya nilai kembaliannya yang memberi tahu apakah tulis ke disk berhasil
    // (apply() tak punya hasil). Berkas kecil; pemanggil UI menjalankannya di Dispatchers.IO.
    @Suppress("ApplySharedPref")
    private fun saveCustomPresets(context: Context, list: List<CustomPreset>): Boolean {
        val arr = org.json.JSONArray()
        list.forEach { p ->
            val obj = org.json.JSONObject()
            obj.put("name", p.name)
            obj.put("bass", p.bass.toDouble())
            obj.put("virtualizer", p.virtualizer.toDouble())
            obj.put("loudness", p.loudness.toDouble())
            // Batch 63: ditulis SELALU (termasuk array kosong `[]` kalau equalizerBandCount
            // 0/tidak didukung device) — beda dari baca (optJSONArray toleran field hilang),
            // tulis selalu eksplisit supaya preset yang disimpan SETELAH batch ini konsisten
            // strukturnya, tidak ambigu antara "sengaja kosong" vs "field belum ada".
            val eqArr = org.json.JSONArray()
            p.eqBands.forEach { eqArr.put(it) }
            obj.put("eqBands", eqArr)
            arr.put(obj)
        }
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_CUSTOM_PRESETS, arr.toString()).commit()
    }

    /** Batch 114 (Fase 8 roadmap item D — Export/Import preset): hasil operasi impor,
     *  dipakai UI (SettingsScreen.kt) buat tampilkan status sukses/gagal + jumlah preset
     *  tanpa exception nyasar ke Compose. */
    data class ImportResult(val success: Boolean, val importedCount: Int)

    /** Ekspor SEMUA custom preset jadi 1 string JSON (envelope, bukan array polos) —
     *  siap ditulis ke file lewat Storage Access Framework (SettingsScreen.kt). Envelope
     *  ("app"+"exportVersion"+"presets") dipakai (bukan array `getCustomPresets` mentah)
     *  supaya `importCustomPresetsFromJson` bisa validasi asal file dulu sebelum parse,
     *  dan forward-compatible kalau field baru ditambah batch depan tanpa breaking parser
     *  lama. TIDAK mengubah format penyimpanan internal (`KEY_CUSTOM_PRESETS`) sama sekali
     *  — murni fungsi baca+serialize terpisah, 0 risiko ke data yang sudah tersimpan. */
    fun exportCustomPresetsToJson(context: Context): String {
        val arr = org.json.JSONArray()
        getCustomPresets(context).forEach { p ->
            val obj = org.json.JSONObject()
            obj.put("name", p.name)
            obj.put("bass", p.bass.toDouble())
            obj.put("virtualizer", p.virtualizer.toDouble())
            obj.put("loudness", p.loudness.toDouble())
            val eqArr = org.json.JSONArray()
            p.eqBands.forEach { eqArr.put(it) }
            obj.put("eqBands", eqArr)
            arr.put(obj)
        }
        val envelope = org.json.JSONObject()
        envelope.put("app", "Boomly")
        envelope.put("exportVersion", 1)
        envelope.put("presets", arr)
        return envelope.toString(2)
    }

    /** Impor preset dari string JSON (hasil `exportCustomPresetsToJson` DI ATAS, atau
     *  array polos lama buat kompatibilitas mundur). Parsing ATOMIK per-entry: 1 entry
     *  korup di-skip (bukan gagalkan seluruh file, pola sama seperti `getCustomPresets`
     *  yang toleran field hilang), tapi TIDAK ADA state ditulis sama sekali kalau file
     *  gagal diparse total (JSON tidak valid / bukan objek atau array) — mencegah data
     *  preset existing user ikut rusak/kepotong cuma gara-gara file impor korup. Nama
     *  sama akan MENIMPA (reuse `addCustomPreset`, konsisten dengan simpan manual). */
    fun importCustomPresetsFromJson(context: Context, json: String): ImportResult {
        return try {
            val root = org.json.JSONTokener(json).nextValue()
            val arr: org.json.JSONArray = when (root) {
                is org.json.JSONObject -> root.optJSONArray("presets") ?: return ImportResult(false, 0)
                is org.json.JSONArray -> root
                else -> return ImportResult(false, 0)
            }
            val imported = (0 until arr.length()).mapNotNull { i ->
                try {
                    val obj = arr.getJSONObject(i)
                    val eqArr = obj.optJSONArray("eqBands")
                    val eqBands = if (eqArr != null) (0 until eqArr.length()).map { j -> eqArr.getInt(j) } else emptyList()
                    CustomPreset(
                        obj.getString("name"),
                        obj.getDouble("bass").toFloat(),
                        obj.getDouble("virtualizer").toFloat(),
                        obj.getDouble("loudness").toFloat(),
                        eqBands
                    )
                } catch (_: Exception) {
                    null
                }
            }
            if (imported.isEmpty()) return ImportResult(false, 0)
            imported.forEach { addCustomPreset(context, it) }
            ImportResult(true, imported.size)
        } catch (_: Exception) {
            ImportResult(false, 0)
        }
    }

    // --- Crash log: timestamp file crash terakhir yang SUDAH dilihat user, biar banner
    // "sempat crash" cuma nongol sekali per insiden, bukan tiap kali app dibuka ---
    // --- Batch 407 (permintaan user: pulihkan tab yang terakhir diakses): indeks tab layar utama (Kontrol/Tampilan/Bantuan/Izin) dan tab Pengaturan
    // (Aplikasi/Waktu/Audio/Data) disimpan terpisah. Absen atau di luar 0..lastIndex (mis. jumlah tab berubah di versi baru) = 0, bukan galat. ---
    fun getLastMainTab(context: Context, lastIndex: Int): Int = readTab(context, KEY_LAST_MAIN_TAB, lastIndex)

    fun setLastMainTab(context: Context, index: Int) = writeTab(context, KEY_LAST_MAIN_TAB, index)

    fun getLastSettingsTab(context: Context, lastIndex: Int): Int = readTab(context, KEY_LAST_SETTINGS_TAB, lastIndex)

    fun setLastSettingsTab(context: Context, index: Int) = writeTab(context, KEY_LAST_SETTINGS_TAB, index)

    private fun readTab(context: Context, key: String, lastIndex: Int): Int {
        val stored = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(key, 0)
        return if (stored in 0..lastIndex) stored else 0
    }

    private fun writeTab(context: Context, key: String, index: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putInt(key, index.coerceAtLeast(0)).apply()
    }

    fun getLastSeenCrashTimestamp(context: Context): Long =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getLong(KEY_LAST_SEEN_CRASH, 0L)

    fun setLastSeenCrashTimestamp(context: Context, timestamp: Long) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putLong(KEY_LAST_SEEN_CRASH, timestamp).apply()
    }

    // --- Batch 9: "niat" user (mau service hidup atau tidak), TERPISAH dari
    // AudioEnhancerService.isRunning yang cuma state runtime in-memory (reset ke false
    // kalau process app mati). Dipakai ServiceWatchdogWorker buat bedakan 2 skenario beda:
    // (a) user SENGAJA tekan "Matikan" -> jangan dihidupkan paksa lagi oleh watchdog.
    // (b) OS/OEM battery-killer yang bunuh paksa TANPA sepengetahuan user -> watchdog
    // WAJIB hidupkan lagi, karena ini bukan pilihan user. Default true karena app ini
    // memang didesain "always on" (lihat README) — pertama kali dipasang dianggap user
    // mau langsung aktif, bukan mau mati duluan.
    fun getUserWantsRunning(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_USER_WANTS_RUNNING, true)

    fun setUserWantsRunning(context: Context, wantsRunning: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_USER_WANTS_RUNNING, wantsRunning).apply()
    }

    // Batch 119 (Fase 8 item B, Sleep timer): waktu berakhir timer dalam epoch ms
    // (`System.currentTimeMillis()`), 0 = tidak ada timer aktif. Disimpan di prefs (bukan
    // cuma field Service) supaya timer bisa dilanjutkan kalau Service di-restart OS
    // (START_STICKY) sebelum waktunya habis, dan supaya UI (SettingsScreen.kt) bisa baca
    // sisa waktu tanpa bind ke Service. Key baru, absen = 0 = tanpa timer (0 migrasi).
    private const val KEY_SLEEP_TIMER_END_AT = "sleep_timer_end_at"

    fun getSleepTimerEndAt(context: Context): Long =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getLong(KEY_SLEEP_TIMER_END_AT, 0L)

    fun setSleepTimerEndAt(context: Context, endAtMs: Long) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putLong(KEY_SLEEP_TIMER_END_AT, endAtMs).apply()
    }
}
