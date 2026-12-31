package com.audioenhancer.booster

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes

/** Skin widget beranda, TERPISAH dari tema dalam app. Satu pilihan berlaku untuk semua widget.
 *  [key] dipersist di prefs: jangan diubah. */
enum class WidgetSkin(
    val key: String,
    val label: String,
    @DrawableRes val background: Int,
    @DrawableRes val panelOff: Int,
    @DrawableRes val panelOn: Int,
    @DrawableRes val knobOff: Int,
    @DrawableRes val knobOn: Int,
    @ColorRes val textOff: Int,
    @ColorRes val textOn: Int,
    @ColorRes val eqOff: Int,
    @ColorRes val eqOn: Int
) {
    COSMIC(
        "cosmic", "Cosmic Violet", R.drawable.widget_background,
        R.drawable.widget_panel_off, R.drawable.widget_panel_on,
        R.drawable.widget_status_dot_off, R.drawable.widget_status_dot_on,
        R.color.widget_text_secondary, R.color.widget_text_active, R.color.widget_eq_off, R.color.widget_eq_on
    ),
    OBSIDIAN(
        "obsidian", "Obsidian Cyan", R.drawable.widget_obsidian_bg,
        R.drawable.widget_obsidian_panel_off, R.drawable.widget_obsidian_panel_on,
        R.drawable.widget_obsidian_knob_off, R.drawable.widget_obsidian_knob_on,
        R.color.widget_neutral_text, R.color.widget_obsidian_accent, R.color.widget_neutral_eq, R.color.widget_obsidian_accent
    ),
    RACING(
        "racing", "Racing Green", R.drawable.widget_racing_bg,
        R.drawable.widget_racing_panel_off, R.drawable.widget_racing_panel_on,
        R.drawable.widget_racing_knob_off, R.drawable.widget_racing_knob_on,
        R.color.widget_neutral_text, R.color.widget_racing_accent, R.color.widget_neutral_eq, R.color.widget_racing_accent
    ),
    AMBER(
        "amber", "Amber Deck", R.drawable.widget_amber_bg,
        R.drawable.widget_amber_panel_off, R.drawable.widget_amber_panel_on,
        R.drawable.widget_amber_knob_off, R.drawable.widget_amber_knob_on,
        R.color.widget_neutral_text, R.color.widget_amber_accent, R.color.widget_neutral_eq, R.color.widget_amber_accent
    );

    companion object {
        fun fromKey(key: String?): WidgetSkin = entries.firstOrNull { it.key == key } ?: COSMIC
    }
}
