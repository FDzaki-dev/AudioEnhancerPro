package com.audioenhancer.booster

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Unit test pertama untuk PrefsHelper. Sebelumnya semua verifikasi persistensi
 * (bass/virtualizer/loudness/preset/tema/equalizer) hanya dicek manual lewat
 * install-and-poke, tidak ada automated test sama sekali.
 *
 * Pakai Robolectric karena PrefsHelper bergantung ke android.content.Context
 * (SharedPreferences) — bukan pure-Kotlin, jadi tidak bisa dites dengan JUnit polos.
 */
// Batch 202: Application POLOS, bukan `AudioEnhancerApp` dari manifest. `AudioEnhancerApp.onCreate`
// memanggil `ServiceWatchdogWorker.schedule` → `WorkManager.getInstance`, yang di Robolectric melempar
// "WorkManager is not initialized properly" sebelum satu tes pun jalan (laporan CI run1/run2).
// Tes ini hanya butuh Context + SharedPreferences, tidak butuh watchdog.
@Config(application = Application::class)
@RunWith(RobolectricTestRunner::class)
class PrefsHelperTest {

    private val context by lazy { ApplicationProvider.getApplicationContext<android.content.Context>() }

    // Batch 165: commit() SENGAJA sinkron — kondisi awal tiap tes harus sudah tertulis sebelum tes jalan.
    // Lint ApplySharedPref (muncul sejak checkTestSources, Batch 164) tidak relevan untuk setup tes.
    @Suppress("ApplySharedPref")
    @Before
    fun clearPrefs() {
        context.getSharedPreferences("audio_enhancer_prefs", android.content.Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun `bass strength round-trips through prefs`() {
        PrefsHelper.setBass(context, 750)
        assertEquals(750, PrefsHelper.getBass(context))
    }

    @Test
    fun `virtualizer strength round-trips through prefs`() {
        PrefsHelper.setVirtualizer(context, 300)
        assertEquals(300, PrefsHelper.getVirtualizer(context))
    }

    @Test
    fun `loudness gain round-trips through prefs`() {
        PrefsHelper.setLoudness(context, 1234.5f)
        assertEquals(1234.5f, PrefsHelper.getLoudness(context), 0.001f)
    }

    @Test
    fun `active preset defaults to null when never set`() {
        assertNull(PrefsHelper.getActivePreset(context))
    }

    @Test
    fun `active preset round-trips and can be cleared`() {
        PrefsHelper.setActivePreset(context, "Bass Heavy")
        assertEquals("Bass Heavy", PrefsHelper.getActivePreset(context))

        PrefsHelper.setActivePreset(context, null)
        assertNull(PrefsHelper.getActivePreset(context))
    }

    @Test
    fun `theme mode defaults to system`() {
        assertEquals(PrefsHelper.THEME_MODE_SYSTEM, PrefsHelper.getThemeMode(context))
    }

    @Test
    fun `theme mode round-trips through prefs`() {
        PrefsHelper.setThemeMode(context, PrefsHelper.THEME_MODE_DARK)
        assertEquals(PrefsHelper.THEME_MODE_DARK, PrefsHelper.getThemeMode(context))
    }

    @Test
    fun `equalizer band levels are stored independently per band`() {
        PrefsHelper.setEqualizerBandLevel(context, 0, -300)
        PrefsHelper.setEqualizerBandLevel(context, 1, 450)

        assertEquals(-300, PrefsHelper.getEqualizerBandLevel(context, 0, 0))
        assertEquals(450, PrefsHelper.getEqualizerBandLevel(context, 1, 0))
        // Band yang belum pernah di-set harus tetap balik ke default, bukan ikut band lain.
        assertEquals(0, PrefsHelper.getEqualizerBandLevel(context, 2, 0))
    }

    @Test
    fun `dynamic color defaults to off`() {
        assertEquals(false, PrefsHelper.getUseDynamicColor(context))
    }

    @Test
    fun `dynamic color round-trips through prefs`() {
        PrefsHelper.setUseDynamicColor(context, true)
        assertEquals(true, PrefsHelper.getUseDynamicColor(context))

        PrefsHelper.setUseDynamicColor(context, false)
        assertEquals(false, PrefsHelper.getUseDynamicColor(context))
    }

    // Batch 284: SharedPreferences palsu yang commit()-nya selalu gagal (meniru penyimpanan HP penuh).
    private class FailingEditor(private val real: android.content.SharedPreferences.Editor) :
        android.content.SharedPreferences.Editor by real {
        override fun putString(key: String?, value: String?): android.content.SharedPreferences.Editor {
            real.putString(key, value)
            return this
        }

        override fun commit(): Boolean = false
    }

    private class FailingPrefs(private val real: android.content.SharedPreferences) :
        android.content.SharedPreferences by real {
        override fun edit(): android.content.SharedPreferences.Editor = FailingEditor(real.edit())
    }

    private fun storageFullContext() = object : android.content.ContextWrapper(context) {
        override fun getSharedPreferences(name: String?, mode: Int): android.content.SharedPreferences =
            FailingPrefs(super.getSharedPreferences(name, mode))
    }

    @Test
    fun `adding a custom preset reports success`() {
        val ok = PrefsHelper.addCustomPreset(context, PrefsHelper.CustomPreset("Ok", 1f, 2f, 3f))
        assertTrue(ok)
        assertEquals(listOf("Ok"), PrefsHelper.getCustomPresets(context).map { it.name })
    }

    @Test
    fun `adding a custom preset reports failure when storage write fails and keeps old presets`() {
        PrefsHelper.addCustomPreset(context, PrefsHelper.CustomPreset("Lama", 1f, 2f, 3f))

        val ok = PrefsHelper.addCustomPreset(storageFullContext(), PrefsHelper.CustomPreset("Baru", 4f, 5f, 6f))

        assertFalse(ok)
        assertEquals(listOf("Lama"), PrefsHelper.getCustomPresets(context).map { it.name })
    }

    @Test
    fun `custom presets are empty when never saved`() {
        assertEquals(emptyList<PrefsHelper.CustomPreset>(), PrefsHelper.getCustomPresets(context))
    }

    @Test
    fun `custom preset round-trips through JSON serialization`() {
        val preset = PrefsHelper.CustomPreset(name = "Malam Hari", bass = 700f, virtualizer = 250f, loudness = 1500.5f)
        PrefsHelper.addCustomPreset(context, preset)

        val loaded = PrefsHelper.getCustomPresets(context)
        assertEquals(1, loaded.size)
        assertEquals(preset.name, loaded[0].name)
        assertEquals(preset.bass, loaded[0].bass, 0.001f)
        assertEquals(preset.virtualizer, loaded[0].virtualizer, 0.001f)
        assertEquals(preset.loudness, loaded[0].loudness, 0.001f)
    }

    @Test
    fun `multiple custom presets are stored independently in the JSON array`() {
        PrefsHelper.addCustomPreset(context, PrefsHelper.CustomPreset("Preset A", 100f, 100f, 100f))
        PrefsHelper.addCustomPreset(context, PrefsHelper.CustomPreset("Preset B", 200f, 200f, 200f))

        val loaded = PrefsHelper.getCustomPresets(context)
        assertEquals(2, loaded.size)
        assertEquals(setOf("Preset A", "Preset B"), loaded.map { it.name }.toSet())
    }

    @Test
    fun `saving a custom preset with an existing name overwrites it instead of duplicating`() {
        PrefsHelper.addCustomPreset(context, PrefsHelper.CustomPreset("Favorit", 100f, 100f, 100f))
        PrefsHelper.addCustomPreset(context, PrefsHelper.CustomPreset("Favorit", 999f, 999f, 999f))

        val loaded = PrefsHelper.getCustomPresets(context)
        assertEquals(1, loaded.size)
        assertEquals(999f, loaded[0].bass, 0.001f)
    }

    @Test
    fun `deleting a custom preset removes only that preset by name`() {
        PrefsHelper.addCustomPreset(context, PrefsHelper.CustomPreset("Simpan", 100f, 100f, 100f))
        PrefsHelper.addCustomPreset(context, PrefsHelper.CustomPreset("Hapus", 200f, 200f, 200f))

        PrefsHelper.deleteCustomPreset(context, "Hapus")

        val loaded = PrefsHelper.getCustomPresets(context)
        assertEquals(1, loaded.size)
        assertEquals("Simpan", loaded[0].name)
    }

    // Batch 63 (roadmap Fase 0 #7, audit Gap #16): eqBands baru di CustomPreset.
    @Test
    fun `custom preset with eq bands round-trips through JSON serialization`() {
        val preset = PrefsHelper.CustomPreset(
            name = "Malam Hari EQ",
            bass = 700f,
            virtualizer = 250f,
            loudness = 1500.5f,
            eqBands = listOf(-300, 0, 150, 600, -1200)
        )
        PrefsHelper.addCustomPreset(context, preset)

        val loaded = PrefsHelper.getCustomPresets(context)
        assertEquals(1, loaded.size)
        assertEquals(preset.eqBands, loaded[0].eqBands)
    }

    // Preset lama (disimpan sebelum Batch 63) tidak punya key "eqBands" di JSON sama sekali —
    // simulasikan dengan menulis SharedPreferences langsung (BUKAN lewat addCustomPreset, yang
    // sekarang SELALU nulis field ini), pastikan getCustomPresets() tidak crash & isi emptyList().
    @Test
    fun `legacy custom preset json without eqBands field loads with empty eq list`() {
        val legacyJson = """[{"name":"Lama","bass":100.0,"virtualizer":100.0,"loudness":100.0}]"""
        context.getSharedPreferences("audio_enhancer_prefs", android.content.Context.MODE_PRIVATE).edit()
            .putString("custom_presets_json", legacyJson).apply()

        val loaded = PrefsHelper.getCustomPresets(context)
        assertEquals(1, loaded.size)
        assertEquals("Lama", loaded[0].name)
        assertEquals(emptyList<Int>(), loaded[0].eqBands)
    }

    @Test
    fun `last seen crash timestamp defaults to zero`() {
        assertEquals(0L, PrefsHelper.getLastSeenCrashTimestamp(context))
    }

    @Test
    fun `last seen crash timestamp round-trips through prefs`() {
        PrefsHelper.setLastSeenCrashTimestamp(context, 1_700_000_000_000L)
        assertEquals(1_700_000_000_000L, PrefsHelper.getLastSeenCrashTimestamp(context))
    }

    @Test
    fun `app theme style defaults to amoled glass`() {
        assertEquals(PrefsHelper.APP_THEME_AMOLED_GLASS, PrefsHelper.getAppThemeStyle(context))
    }

    @Test
    fun `app theme style round-trips through prefs`() {
        PrefsHelper.setAppThemeStyle(context, PrefsHelper.APP_THEME_RADICAL_SKEUO)
        assertEquals(PrefsHelper.APP_THEME_RADICAL_SKEUO, PrefsHelper.getAppThemeStyle(context))

        PrefsHelper.setAppThemeStyle(context, PrefsHelper.APP_THEME_AMOLED_GLASS)
        assertEquals(PrefsHelper.APP_THEME_AMOLED_GLASS, PrefsHelper.getAppThemeStyle(context))
    }

    // Batch 407: pulihkan tab yang terakhir diakses (layar utama + Pengaturan, dua key terpisah).
    @Test
    fun `last tabs default to the first tab`() {
        assertEquals(0, PrefsHelper.getLastMainTab(context, 3))
        assertEquals(0, PrefsHelper.getLastSettingsTab(context, 3))
    }

    @Test
    fun `last main tab and last settings tab round-trip independently`() {
        PrefsHelper.setLastMainTab(context, 2)
        PrefsHelper.setLastSettingsTab(context, 3)
        assertEquals(2, PrefsHelper.getLastMainTab(context, 3))
        assertEquals(3, PrefsHelper.getLastSettingsTab(context, 3))
        PrefsHelper.setLastMainTab(context, 1)
        assertEquals(1, PrefsHelper.getLastMainTab(context, 3))
        assertEquals(3, PrefsHelper.getLastSettingsTab(context, 3))
    }

    @Test
    fun `hide from recents defaults to on and round-trips`() {
        assertTrue(PrefsHelper.getHideFromRecents(context))
        PrefsHelper.setHideFromRecents(context, false)
        assertFalse(PrefsHelper.getHideFromRecents(context))
    }

    @Test
    fun `stored tab outside the current range falls back to the first tab`() {
        PrefsHelper.setLastMainTab(context, 3)
        assertEquals("jumlah tab menyusut di versi baru", 0, PrefsHelper.getLastMainTab(context, 2))
        PrefsHelper.setLastSettingsTab(context, -5)
        assertEquals("indeks negatif ditulis sebagai 0", 0, PrefsHelper.getLastSettingsTab(context, 3))
    }
}
