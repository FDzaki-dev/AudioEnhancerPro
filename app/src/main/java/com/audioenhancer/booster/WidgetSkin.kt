package com.audioenhancer.booster

import androidx.annotation.ColorRes

/** Skin widget beranda, TERPISAH dari tema dalam app; skin tema baru ditambah hanya setelah mockup di-ACC. COSMIC = layout klasik; lainnya digambar [WidgetSkinArt].
 *  [key] dipersist di prefs: jangan diubah. */
enum class WidgetSkin(val key: String, val label: String, @ColorRes val accent: Int) {
    COSMIC("cosmic", "Cosmic Violet", R.color.widget_text_active),
    OBSIDIAN("obsidian", "Obsidian Tide", R.color.widget_obsidian_accent),
    RACING("racing", "Racing Green", R.color.widget_racing_accent),
    AMBER("amber", "Amber Deck", R.color.widget_amber_accent),
    CATHEDRAL("cathedral", "Aurora Cathedral", R.color.widget_cathedral_accent),
    PINE("pine", "Misty Pine", R.color.widget_pine_accent),
    STUDIO("studio", "Studio Equalizer", R.color.widget_studio_accent),
    SERENE("serene", "Serene M3", R.color.widget_serene_accent),
    DUSK("dusk", "Cosmic Dusk", R.color.widget_dusk_accent),
    SYNTH("synth", "Synthwave Noir", R.color.widget_synth_accent),
    SUBZERO("subzero", "Subzero Cartography", R.color.widget_subzero_accent);

    companion object {
        fun fromKey(key: String?): WidgetSkin = entries.firstOrNull { it.key == key } ?: COSMIC
    }
}
