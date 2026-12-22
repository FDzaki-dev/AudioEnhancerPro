package com.audioenhancer.booster

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 305 (bukti log 11 Nov: M3 `Slider` memproses sentuhan vertikal/diagonal dan menulis 0% setelah jari lepas, melewati
 * bendera `touching`) memindahkan penangkap sentuh ke lapisan saudara di atas `Slider`; tes ikut disesuaikan.
 * Batch 304 menambah penjaga untuk event janggal, ringkasan log per drag, dan pendeteksi nilai turun ke awal rentang.
 * Batch 303 — penjaga sumber untuk laporan "slider digeser lalu jari menjauh dari lintasan langsung terhempas ke 0%".
 * Penyebab pasti belum terbukti; tes ini mengunci tiga pengaman (geseran per-event, bendera `touching`, log lonjakan)
 * supaya tidak hilang diam-diam. JVM murni (membaca sumber), pola sama dengan penjaga sumber lain di proyek ini.
 */
class SliderDragGuardTest {

    private val source: String by lazy {
        val relative = "src/main/java/com/audioenhancer/booster/SkeuomorphicComponents.kt"
        val file = listOf(File(relative), File("app/$relative")).firstOrNull { it.isFile }
        checkNotNull(file) { "SkeuomorphicComponents.kt tidak ditemukan" }.readText()
            .lines().joinToString("\n") { it.substringBefore("//") }
    }

    private val dragBody: String
        get() = source.substringAfter("private fun Modifier.thumbOnlyDrag(").substringBefore("\n/** Batch 169")

    private val featureBody: String
        get() = source.substringAfter("internal fun FeatureControl(").substringBefore("\n/** Batch 88")

    @Test
    fun `geseran jari dijumlahkan dari perubahan posisi per event`() {
        assertTrue(dragBody.contains("positionChangeIgnoreConsumed()"))
        assertTrue(dragBody.contains("totalX += moved.x"))
        assertFalse("tidak boleh kembali ke posisi - posisi-down", dragBody.contains("change.position - down.position"))
    }

    @Test
    fun `bendera touching diset selama sentuhan dan selalu dibersihkan`() {
        assertTrue(dragBody.contains("touching.value = true"))
        val finallyBlock = dragBody.substringAfter("} finally {").substringBefore("\n        }\n")
        assertTrue("touching harus direset di finally", finallyBlock.contains("touching.value = false"))
    }

    @Test
    fun `onValueChange internal Slider M3 diabaikan selagi jari menyentuh`() {
        val slider = featureBody.substringAfter("Slider(").substringBefore("valueRange = valueRange")
        assertTrue(slider.contains("if (touching.value)"))
        assertTrue("onValueChange luar hanya dipanggil di cabang else dari penjaga touching", slider.indexOf("onValueChange(snapped)") > slider.indexOf("} else {"))
        assertFalse("haptic akhir drag hanya dari thumbOnlyDrag", slider.contains("onValueChangeFinished"))
        assertTrue(featureBody.contains("latestOnDragEnd, touching, title)"))
    }

    @Test
    fun `sentuhan ditangkap lapisan saudara di atas Slider sehingga M3 tak pernah menerima event`() {
        val sliderStart = featureBody.indexOf("Slider(")
        val overlayStart = featureBody.indexOf(".matchParentSize()")
        val gestureStart = featureBody.indexOf(".thumbOnlyDrag(")
        assertTrue("lapisan sentuh memakai matchParentSize", overlayStart > 0)
        assertTrue("lapisan sentuh digambar SETELAH Slider (z-order paling atas)", overlayStart > sliderStart)
        assertTrue("thumbOnlyDrag dipasang di lapisan itu, bukan di Slider", gestureStart > overlayStart)
        val sliderModifier = featureBody.substring(sliderStart, overlayStart).substringAfter("modifier = Modifier")
        assertFalse("modifier Slider tak boleh lagi memuat thumbOnlyDrag", sliderModifier.contains("thumbOnlyDrag"))
        assertTrue("padding atas pindah ke Box pembungkus", featureBody.contains("Box(modifier = Modifier.fillMaxWidth().padding(top = sliderTopGap))"))
    }

    @Test
    fun `lonjakan nilai lebih dari separuh rentang dicatat di logcat`() {
        assertTrue(dragBody.contains("android.util.Log.w("))
        assertTrue(dragBody.contains("\"SliderDrag\""))
        assertTrue(dragBody.contains("span * 0.5f"))
    }

    @Test
    fun `event geser janggal diabaikan dan tiap drag dirangkum di logcat`() {
        assertTrue(dragBody.contains("!moved.x.isFinite()"))
        assertTrue(dragBody.contains("trackWidthPx * 0.6f"))
        assertTrue("event janggal dilewati dengan continue sebelum menambah geseran", dragBody.indexOf("continue") < dragBody.indexOf("totalX += moved.x"))
        assertTrue(dragBody.contains("drag selesai [\$label]"))
        assertTrue(dragBody.contains("dikonsumsiInduk=\$consumedByParent"))
        assertTrue("ringkasan dicatat di finally", dragBody.substringAfter("} finally {").contains("drag selesai"))
    }

    @Test
    fun `nilai turun ke awal rentang dan callback M3 yang diabaikan dicatat sebagai bukti`() {
        assertTrue(featureBody.contains("SideEffect {"))
        assertTrue(featureBody.contains("nilai turun ke awal rentang"))
        assertTrue(featureBody.contains("onValueChange internal M3 diabaikan selagi menyentuh"))
    }

    @Test
    fun `slider mengikuti jari dari titik mana pun dan tetap dibatasi 0 sampai 1`() {
        assertTrue(dragBody.contains("(anchorFraction + sign * totalX / trackWidthPx).coerceIn(0f, 1f)"))
        assertTrue(dragBody.contains("val anchorFraction = if (nearThumb) startFraction else touchFraction"))
        assertTrue("ketukan hanya bila belum jadi geser/gulir", dragBody.contains("!decided && !downTaken"))
    }

    @Test
    fun `lembar bawah digambar di jendela utama bukan jendela terpisah`() {
        assertFalse("ModalBottomSheet = jendela terpisah (geser slider tertinggal)", source.contains("ModalBottomSheet("))
        assertTrue(source.contains("internal fun SkeuSheetHost("))
    }

    @Test
    fun `isian trek dipanggang sekali dan hanya digunting per frame`() {
        val track = source.substringAfter("private fun SkeuSliderTrack(").substringBefore("private fun SkeuSliderThumb(")
        assertTrue(track.contains("drawWithCache"))
        assertTrue(track.contains("clipRect("))
        assertFalse("tanpa clipPath per frame", track.contains("clipPath("))
    }

    @Test
    fun `thumb mengikuti jari tanpa loncat sementara nilai tetap ter-snap`() {
        assertTrue(dragBody.contains("visual.floatValue = r.start + fraction * span"))
        assertTrue("dibersihkan saat gestur selesai", dragBody.substringAfter("} finally {").contains("visual.floatValue = Float.NaN"))
        assertTrue(featureBody.contains("value = if (visual.floatValue.isNaN()) value else visual.floatValue"))
        assertTrue("nilai yang diterapkan tetap kelipatan langkah", dragBody.contains("onDrag.value.invoke(snapped)"))
    }
}
