#!/usr/bin/env python3
"""Widget beranda Aurora Borealis: Cosmic Violet (Batch 440). Jalankan dari root repo.
Menulis pelat, panel on/off, tirai aurora, dan token warna. Knob: hanya warna yang diganti (sekali, idempoten)."""
import re
from pathlib import Path

RES = Path("app/src/main/res")
DRAW = RES / "drawable"
NS = 'xmlns:android="http://schemas.android.com/apk/res/android"'
HEAD = '<?xml version="1.0" encoding="utf-8"?>\n<!-- Aurora Borealis: Cosmic Violet. Dihasilkan docs/widget_aurora_gen.py; ubah lewat skrip. -->\n'
# Palet = fase 2 BorealPhaseAccents (Theme.kt): violet, glacial cyan, magenta.
V, C, M = "A855F7", "00D9F5", "EC4899"

def corners(tl, tr, br, bl):
    return (f'<corners android:topLeftRadius="{tl}" android:topRightRadius="{tr}" '
            f'android:bottomRightRadius="{br}" android:bottomLeftRadius="{bl}" />')

def item(inset, body, extra=""):
    pos = "" if inset is None else " ".join(f'android:{s}="{inset}dp"' for s in ("left", "top", "right", "bottom"))
    return f'    <item {pos}{extra}>\n        {body}\n    </item>\n'

def rect(c, fill):
    return f'<shape android:shape="rectangle">{c}{fill}</shape>'

def grad(a, start, mid, end):
    return (f'<gradient android:angle="{a}" android:startColor="{start}" '
            f'android:centerColor="{mid}" android:endColor="{end}" />')

def radial(x, y, r, rgb, alpha):
    return (f'<gradient android:type="radial" android:centerX="{x}" android:centerY="{y}" '
            f'android:gradientRadius="{r}%" android:startColor="#{alpha}{rgb}" android:endColor="#00{rgb}" />')

def layers(items):
    return f'{HEAD}<layer-list {NS}>\n{"".join(items)}</layer-list>\n'

def star(x, y, size, argb, gravity="left|top"):
    sx, sy = ("right" if "right" in gravity else "left"), ("bottom" if "bottom" in gravity else "top")
    return (f'    <item android:{sx}="{x}dp" android:{sy}="{y}dp" android:width="{size}dp" android:height="{size}dp" '
            f'android:gravity="{gravity}">\n        <shape android:shape="oval"><solid android:color="#{argb}" /></shape>\n    </item>\n')

def plate():
    c = corners("@dimen/widget_corner_radius", *["@dimen/widget_corner_radius_small"] * 3)
    out = [item(i * 1.0, rect(c, f'<solid android:color="#{a}{V}" />'))
           for i, a in enumerate(["06", "09", "0D", "12", "18", "1F"])]
    out.append(item(6, rect(c, grad(315, f"#FF{V}", f"#CC{C}", f"#F2{M}"))))
    out.append(item(7.2, rect(c, grad(315, "@color/widget_card_dark", "@color/widget_deep", "@color/widget_void"))))
    out.append(item(7.2, rect(c, radial(0.1, 0.0, 130, V, "66"))))
    out.append(item(7.2, rect(c, radial(0.95, 1.0, 130, M, "3D"))))
    out += [star(34, 9, 1.3, "CCF5F3FF"), star(104, 9.4, 1, "99C4B5FD"),
            star(24, 9, 1.3, "B3F5F3FF", "right|top"), star(52, 9, 1.2, "8CF5F3FF", "left|bottom"),
            star(46, 9, 1.2, "B3C4B5FD", "right|bottom")]
    return layers(out)

def panel(on):
    c = corners("6dp", "6dp", "24dp", "6dp")
    out = []
    if on:
        out += [item(i * 1.0, rect(c, f'<solid android:color="#{a}{V}" />')) for i, a in enumerate(["0A", "12", "1C", "2A"])]
    else:
        out += [item(None, rect(c, f'<solid android:color="#{a}030108" />'),
                     f'android:left="{d}dp" android:top="{d + 1}dp" android:right="{4 - d}dp" android:bottom="{3 - d}dp"')
                for d, a in ((1, "14"), (2, "24"), (3, "30"))]
    face = (grad(315, "@color/widget_void", "@color/widget_surface", "#FF2A1060") if on
            else grad(315, "@color/widget_card_light", "@color/widget_surface", "@color/widget_deep"))
    out.append(item(4, rect(c, face)))
    out.append(item(4, rect(c, radial(0.85, 1.05, 110, V, "73" if on else "2E"))))
    out.append(f'    <item android:left="8dp" android:top="5dp" android:right="8dp" android:bottom="5dp" '
               f'android:drawable="@drawable/widget_aurora_{"on" if on else "off"}" />\n')
    out += [star(12, 9, 1.2, "B3F5F3FF"), star(58, 8, 1, "D9F5F3FF"), star(96, 11, 1.4, "99C4B5FD"),
            star(16, 9, 1.2, "B3F5F3FF", "right|top"), star(64, 8, 1, "8CF5F3FF", "right|top"),
            star(30, 8, 1.2, "8CC4B5FD", "left|bottom"), star(36, 9, 1, "B3F5F3FF", "right|bottom")]
    out.append(item(4, rect(c, f'<stroke android:width="{1 if on else 0.6}dp" android:color="#{"E6" if on else "66"}{V}" />')))
    return layers(out)

def curtain(on):
    """Tiga pita + berkas tegak. Ujung alpha 0 sehingga aman diregangkan dan tak menembus sudut."""
    k = 1.0 if on else 0.45
    def a(v):
        return f"{round(v * k):02X}"
    ribbons = [
        (V, 0x8C, "M2,30 C40,4 68,44 108,22 C140,5 168,26 198,8 L198,24 C166,44 140,24 108,40 C70,58 40,24 2,46z"),
        (C, 0x59, "M10,20 C46,2 78,26 112,12 C142,0 166,14 190,4 L188,11 C164,24 142,10 112,22 C78,36 46,12 10,30z"),
        (M, 0x52, "M20,54 C56,34 88,60 122,44 C150,32 174,46 196,34 L196,42 C172,56 150,42 122,54 C88,70 56,46 20,60z"),
    ]
    body = ""
    for rgb, alpha, d in ribbons:
        body += (f'    <path android:pathData="{d}">\n        <aapt:attr name="android:fillColor">\n'
                 f'            <gradient android:type="linear" android:startX="0" android:startY="0" android:endX="200" android:endY="0">\n'
                 f'                <item android:offset="0" android:color="#00{rgb}" />\n'
                 f'                <item android:offset="0.5" android:color="#{a(alpha)}{rgb}" />\n'
                 f'                <item android:offset="1" android:color="#00{rgb}" />\n'
                 f'            </gradient>\n        </aapt:attr>\n    </path>\n')
    for x, top, bottom, rgb in ((36, 8, 30, V), (52, 4, 27, V), (96, 6, 28, C), (124, 2, 20, V), (146, 3, 21, M), (170, 4, 19, V)):
        body += (f'    <path android:pathData="M{x},{top} h3 V{bottom} h-3z">\n        <aapt:attr name="android:fillColor">\n'
                 f'            <gradient android:type="linear" android:startX="0" android:startY="{top}" android:endX="0" android:endY="{bottom}">\n'
                 f'                <item android:offset="0" android:color="#00{rgb}" />\n'
                 f'                <item android:offset="1" android:color="#{a(0x66)}{rgb}" />\n'
                 f'            </gradient>\n        </aapt:attr>\n    </path>\n')
    return (f'{HEAD}<vector {NS}\n    xmlns:aapt="http://schemas.android.com/aapt"\n    android:width="200dp" android:height="64dp"\n'
            f'    android:viewportWidth="200" android:viewportHeight="64">\n{body}</vector>\n')

(DRAW / "widget_background.xml").write_text(plate())
for on in (True, False):
    s = "on" if on else "off"
    (DRAW / f"widget_panel_{s}.xml").write_text(panel(on))
    (DRAW / f"widget_aurora_{s}.xml").write_text(curtain(on))

KNOB = {"#7DE3FF": "#B66DFF", "#FFD98E": "#F472B6", "#05081A": "#0D0520", "#02030A": "#030108", "#EEF2FF": "#F5F3FF"}
for s in ("on", "off"):
    p = DRAW / f"widget_status_dot_{s}.xml"
    t = p.read_text()
    for old, new in KNOB.items():
        t = t.replace(old, new)
    t = re.sub(r"<!--.*?-->", "<!-- Knob daya oktagon, warna Aurora Borealis: Cosmic Violet (Batch 440). -->", t, count=1, flags=re.S)
    p.write_text(t)

COLORS = dict(void="#07030F", gem="#6D28D9", deep="#0E0720", surface="#170B33", card_light="#2A1656",
              card_dark="#1A0D3A", text_primary="#F5F3FF", text_secondary="#C9BCE8", text_active="#D8B4FE",
              glyph_off="#9D8CC4", glyph_on="#E9D5FF", eq_off="#8673B0", eq_on="#00D9F5")
p = RES / "values/widget_theme.xml"
t = p.read_text()
for name, val in COLORS.items():
    t, n = re.subn(rf'(<color name="widget_{name}">)#\w+(</color>).*', rf'\g<1>{val}\g<2>', t)
    assert n == 1, name
t = re.sub(r"<!-- Batch 325 \(rombak.*?-->", "<!-- Batch 440: token widget Aurora Borealis: Cosmic Violet (palet = fase Cosmic Violet di Theme.kt). Pelat/panel: docs/widget_aurora_gen.py. -->", t, count=1, flags=re.S)
p.write_text(t)
