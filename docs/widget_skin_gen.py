#!/usr/bin/env python3
"""Pembangkit drawable skin widget non-bawaan. Jalankan dari akar proyek."""
OUT = "app/src/main/res/drawable/"
# kunci: (pelat, panel timbul, panel cekung, garis redup, aksen)
SKINS = {
    "obsidian": ("#FF05080D", "#FF16202E", "#FF0A111B", "#FF2C3D55", "#FF22D3EE"),
    "racing":   ("#FF081A12", "#FF17392A", "#FF0C2318", "#FF5C5232", "#FFD4AF37"),
    "amber":    ("#FF120D07", "#FF2E2214", "#FF1A1209", "#FF5A4426", "#FFFFB000"),
}
NS = 'xmlns:android="http://schemas.android.com/apk/res/android"'
HEAD = '<?xml version="1.0" encoding="utf-8"?>\n<!-- Dihasilkan docs/widget_skin_gen.py; ubah lewat skrip. -->\n'
POWER = "M28,17 V28 M21.5,21.5 A10,10 0 1 0 34.5,21.5"

def plate(inset, fill, line, width):
    return (f'<inset {NS} android:inset="{inset}dp">\n  <shape android:shape="rectangle">\n'
            f'    <solid android:color="{fill}" />\n    <stroke android:width="{width}dp" android:color="{line}" />\n'
            f'    <corners android:radius="@dimen/widget_corner_radius" />\n  </shape>\n</inset>\n')

def knob(fill, line, glyph):
    circle = "M28,4 A24,24 0 1 1 27.99,4 Z"
    return (f'<vector {NS} android:width="56dp" android:height="56dp" android:viewportWidth="56" android:viewportHeight="56">\n'
            f'  <path android:fillColor="{fill}" android:strokeColor="{line}" android:strokeWidth="2" android:pathData="{circle}" />\n'
            f'  <path android:strokeColor="{glyph}" android:strokeWidth="3" android:strokeLineCap="round" android:pathData="{POWER}" />\n</vector>\n')

for key, (base, up, down, dim, accent) in SKINS.items():
    files = {
        "bg": plate(6, base, dim, 1),
        "panel_off": plate(4, up, dim, 1),
        "panel_on": plate(4, down, accent, 1.5),
        "knob_off": knob(up, dim, "#FF9AA3AE"),
        "knob_on": knob(down, accent, accent),
    }
    for part, body in files.items():
        with open(f"{OUT}widget_{key}_{part}.xml", "w") as f:
            f.write(HEAD + body)
