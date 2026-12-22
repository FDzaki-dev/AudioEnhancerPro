#!/usr/bin/env python3
"""Widget beranda Aurora Borealis: Cosmic Violet (Batch 440, bentuk Batch 441). Jalankan dari root repo.
Menulis pelat, panel on/off, tirai aurora, dan token warna. Bentuk = bahasa Aurora di app: pelat 12 dp + siku HUD,
panel/knob terpotong kiri-atas & kanan-bawah (BorealKnobShape), batang equalizer miring."""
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

def vec(w, h, body, vw=None, vh=None):
    return (f'<vector android:width="{w}dp" android:height="{h}dp" android:viewportWidth="{vw or w}" '
            f'android:viewportHeight="{vh or h}">{body}</vector>')

def fill(d, color):
    return f'<path android:fillColor="{color}" android:pathData="{d}" />'

def line(d, color, width):
    return f'<path android:strokeColor="{color}" android:strokeWidth="{width}" android:pathData="{d}" />'

def placed(attrs, inner):
    return f'    <item {" ".join(f"android:{k}=\"{v}\"" for k, v in attrs.items())}>\n        {inner}\n    </item>\n'

def solid(color):
    return f'<shape android:shape="rectangle"><solid android:color="{color}" /></shape>'

def plate():
    c = corners(*["@dimen/widget_corner_radius"] * 4)
    out = [item(i * 1.0, rect(c, f'<solid android:color="#{a}{V}" />'))
           for i, a in enumerate(["06", "09", "0D", "12", "18", "1F"])]
    out.append(item(6, rect(c, grad(315, f"#FF{V}", f"#4D{C}", f"#CC{M}"))))
    out.append(item(7.2, rect(c, grad(315, "@color/widget_card_dark", "@color/widget_deep", "@color/widget_void"))))
    out.append(item(7.2, rect(c, radial(0.1, 0.0, 130, V, "66"))))
    out.append(item(7.2, rect(c, radial(0.95, 1.0, 130, M, "3D"))))
    # Strip atas 3 warna.
    out.append(placed(dict(left="20dp", right="20dp", top="7.2dp", height="2dp", gravity="top|fill_horizontal"),
                      f'<shape android:shape="rectangle">{grad(0, f"#FF{V}", f"#FF{C}", f"#FF{M}")}</shape>'))
    # Siku HUD kiri-atas dan kanan-bawah (ukuran tetap, tak ikut teregang).
    out.append(placed(dict(left="9dp", top="9dp", width="12dp", height="12dp", gravity="left|top"),
                      vec(12, 12, line("M1,12 V1 H12", f"#{C}", 1.6))))
    out.append(placed(dict(right="9dp", bottom="9dp", width="12dp", height="12dp", gravity="right|bottom"),
                      vec(12, 12, line("M11,0 V11 H0", f"#{C}", 1.6))))
    return layers(out)

CUT = 12

def panel(on):
    """Persegi terpotong kiri-atas + kanan-bawah, disusun dari potongan agar potongan sudut tak distorsi di ukuran apa pun."""
    face = "#FF28105A" if on else "@color/widget_card_light"
    edge = f"#FF{V}" if on else f"#80{V}"
    s = 1.4 if on else 0.8
    i, k = 4, 4 + CUT
    box = lambda **kw: {key: (v if key == "gravity" else f"{v}dp") for key, v in kw.items()}
    out = [
        placed(box(left=k, right=k, top=i, bottom=i), solid(face)),
        placed(box(left=i, top=k, bottom=i, width=CUT, gravity="left|fill_vertical"), solid(face)),
        placed(box(right=i, top=i, bottom=k, width=CUT, gravity="right|fill_vertical"), solid(face)),
        placed(box(left=i, top=i, width=CUT, height=CUT, gravity="left|top"), vec(CUT, CUT, fill(f"M{CUT},0 V{CUT} H0z", face))),
        placed(box(right=i, bottom=i, width=CUT, height=CUT, gravity="right|bottom"), vec(CUT, CUT, fill(f"M0,0 H{CUT} L0,{CUT}z", face))),
        f'    <item android:left="8dp" android:top="5dp" android:right="8dp" android:bottom="5dp" '
        f'android:drawable="@drawable/widget_aurora_{"on" if on else "off"}" />\n',
        placed(box(left=k, right=i, top=i, height=s, gravity="top|fill_horizontal"), solid(edge)),
        placed(box(left=i, right=k, bottom=i, height=s, gravity="bottom|fill_horizontal"), solid(edge)),
        placed(box(left=i, top=k, bottom=i, width=s, gravity="left|fill_vertical"), solid(edge)),
        placed(box(right=i, top=i, bottom=k, width=s, gravity="right|fill_vertical"), solid(edge)),
        placed(box(left=i, top=i, width=CUT, height=CUT, gravity="left|top"), vec(CUT, CUT, line(f"M0,{CUT} L{CUT},0", edge, s * 1.4))),
        placed(box(right=i, bottom=i, width=CUT, height=CUT, gravity="right|bottom"), vec(CUT, CUT, line(f"M{CUT},0 L0,{CUT}", edge, s * 1.4))),
    ]
    if on:
        out.append(placed(box(left=18, right=26, bottom=7, height=1.5, gravity="bottom|fill_horizontal"),
                          f'<shape android:shape="rectangle">{grad(0, f"#00{C}", f"#FF{C}", f"#00{C}")}</shape>'))
    return layers(out)

def cut_path(x, y, size, cut):
    e, f = x + size, y + size
    return f"M{x + cut},{y} H{e} V{f - cut} L{e - cut},{f} H{x} V{y + cut}z"

def knob(on):
    """Knob = BorealKnobShape (potong 34%) + reticle + ikon daya."""
    glow = f"#{V}"
    body = ""
    if on:
        for off, a in ((0, "14"), (1.5, "22"), (3, "38")):
            body += fill(cut_path(2 + off, 2 + off, 52 - 2 * off, 17), f"#{a}{V}")
    body += fill(cut_path(6, 6, 44, 15), glow if on else "#806D28D9")
    body += fill(cut_path(7.8, 7.8, 40.4, 13.8), "#FF0D0520" if on else "@color/widget_card_light")
    body += line(cut_path(11, 11, 34, 11.5), f"#99{C}" if on else "#409D8CC4", 0.8)
    body += line("M28,2 V9 M28,47 V54 M2,28 H9 M47,28 H54", f"#{C}" if on else "#669D8CC4", 1.4)
    body += line("M46,3 H53 V10 M10,53 H3 V46", f"#{M}" if on else "#669D8CC4", 1.4)
    power = ("M13,3h-2v10h2V3zm4.83,2.17l-1.42,1.42C17.99,7.86 19,9.81 19,12c0,3.87 -3.13,7 -7,7s-7,-3.13 -7,-7c0,-2.19 1.01,-4.14 2.58,-5.42"
             "L6.17,5.17C4.23,6.82 3,9.26 3,12c0,4.97 4.03,9 9,9s9,-4.03 9,-9c0,-2.74 -1.23,-5.18 -3.17,-6.83z")
    body += ('<group android:translateX="17" android:translateY="17" android:scaleX="0.92" android:scaleY="0.92">'
             + fill(power, "@color/widget_glyph_on" if on else "@color/widget_glyph_off") + "</group>")
    return f'{HEAD}<vector {NS} android:width="56dp" android:height="56dp" android:viewportWidth="56" android:viewportHeight="56">\n{body}\n</vector>\n'

def equalizer():
    """Batang berujung miring (searah potongan sudut); putih ber-alpha, diwarnai provider."""
    body = "".join(fill(f"M{x},{top + 3} L{x + 3},{top} V23 H{x}z", color) for x, top, color in
                   ((0, 13, "#A6FFFFFF"), (5.5, 7, "#D9FFFFFF"), (11, 1, "#FFFFFFFF"), (16.5, 9, "#BFFFFFFF"), (22, 4, "#F2FFFFFF")))
    return f'{HEAD}<vector {NS} android:width="25dp" android:height="24dp" android:viewportWidth="25" android:viewportHeight="24">\n{body}\n</vector>\n'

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

for on in (True, False):
    (DRAW / f"widget_status_dot_{'on' if on else 'off'}.xml").write_text(knob(on))
(DRAW / "ic_widget_eq.xml").write_text(equalizer())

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
