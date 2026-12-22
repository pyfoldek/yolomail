#!/usr/bin/env python3
"""Generates YoloMail's colour themes (same OKLCH recipe as Yologram's MaterialYou.java).

Run from the repository root: python3 tools/gen_themes.py
"""
import math, os

PRESETS = [
    ("Violet", 0x6750A4), ("Indigo", 0x3B5BDB), ("Ocean", 0x0B7285), ("Forest", 0x2B8A3E),
    ("Lime", 0x66A80F), ("Amber", 0xF08C00), ("Orange", 0xE8590C), ("Pink", 0xD6336C),
    ("Cherry", 0xC2255C), ("Orchid", 0x9C36B5), ("Graphite", 0x495057), ("Sky", 0x1C7ED6),
]
OUT = "app-thunderbird/src/main/res"

def lin(c): return c / 12.92 if c <= .04045 else ((c + .055) / 1.055) ** 2.4
def gam(c): return 12.92 * c if c <= .0031308 else 1.055 * c ** (1 / 2.4) - .055
def cbrt(x): return math.copysign(abs(x) ** (1 / 3), x)

def to_lch(rgb):
    r, g, b = (lin(((rgb >> s) & 255) / 255) for s in (16, 8, 0))
    l = cbrt(.4122214708*r + .5363325363*g + .0514459929*b)
    m = cbrt(.2119034982*r + .6806995451*g + .1073969566*b)
    s = cbrt(.0883024619*r + .2817188376*g + .6299787005*b)
    a = 1.9779984951*l - 2.4285922050*m + .4505937099*s
    bb = .0259040371*l + .7827717662*m - .8086757660*s
    return math.hypot(a, bb), math.degrees(math.atan2(bb, a)) % 360

def from_lch(L, C, h):
    a, b = C * math.cos(math.radians(h)), C * math.sin(math.radians(h))
    l = (L + .3963377774*a + .2158037573*b) ** 3
    m = (L - .1055613458*a - .0638541728*b) ** 3
    s = (L - .0894841775*a - 1.2914855480*b) ** 3
    return (4.0767416621*l - 3.3077115913*m + .2309699292*s,
            -1.2684380046*l + 2.6097574011*m - .3413193965*s,
            -.0041960863*l - .7034186147*m + 1.7076147010*s)

def tone(hc, t):
    h, c = hc
    if t <= 0: return "#000000"
    if t >= 100: return "#FFFFFF"
    y = ((t + 16) / 116) ** 3 if t > 8 else t / 903.3
    L = cbrt(y)
    for _ in range(32):
        v = from_lch(L, c, h)
        if all(-.0015 <= x <= 1.0015 for x in v): break
        c *= .92
    return "#%02X%02X%02X" % tuple(round(255 * min(1, max(0, gam(min(1, max(0, x)))))) for x in v)

def roles(seed, mode):
    c, h = to_lch(seed)
    # Graphite is a deliberate grey: keep it calm instead of boosting its chroma.
    grey = c < .03
    p = (h, .02 if grey else max(.12, min(.20, c)))
    s, n, v = (h, .015 if grey else .05), (h, .006 if grey else .022), (h, .01 if grey else .035)
    t3, e = ((h + 60) % 360, .03 if grey else .09), (29, .17)
    r = {}
    if mode == "Light":
        for name, x in (("Primary", p), ("Secondary", s), ("Tertiary", t3), ("Error", e)):
            r["color" + name] = tone(x, 40); r["colorOn" + name] = tone(x, 100)
            r["color%sContainer" % name] = tone(x, 90); r["colorOn%sContainer" % name] = tone(x, 10)
        surf = dict(Dim=87, Bright=98)
        cont = dict(Lowest=100, Low=96, _=94, High=92, Highest=90)
        base, on, onv, out, outv = 98, 10, 30, 50, 80
        inv, oninv, pinv = 20, 95, 80
    else:
        for name, x in (("Primary", p), ("Secondary", s), ("Tertiary", t3), ("Error", e)):
            r["color" + name] = tone(x, 80); r["colorOn" + name] = tone(x, 20)
            r["color%sContainer" % name] = tone(x, 30); r["colorOn%sContainer" % name] = tone(x, 90)
        k = mode == "Black"
        surf = dict(Dim=0 if k else 6, Bright=20 if k else 24)
        cont = dict(Lowest=0 if k else 4, Low=4 if k else 10, _=8 if k else 12, High=12 if k else 17, Highest=17 if k else 22)
        base, on, onv, out, outv = (0 if k else 6), 90, 80, 60, 30
        inv, oninv, pinv = 90, 20, 40
    for k_, t_ in surf.items(): r["colorSurface" + k_] = tone(n, t_)
    for k_, t_ in cont.items(): r["colorSurfaceContainer" + k_.replace("_", "")] = tone(n, t_)
    r["colorSurface"] = r["android:colorBackground"] = tone(n, base)
    r["colorOnSurface"] = r["colorOnBackground"] = tone(n, on)
    r["colorOnSurfaceVariant"] = tone(v, onv)
    r["colorSurfaceVariant"] = r["colorSurfaceContainerHighest"]
    r["colorOutline"], r["colorOutlineVariant"] = tone(v, out), tone(v, outv)
    r["colorSurfaceInverse"], r["colorOnSurfaceInverse"], r["colorPrimaryInverse"] = tone(n, inv), tone(n, oninv), tone(p, pinv)
    for name, x in (("Primary", p), ("Secondary", s), ("Tertiary", t3)):
        r["color%sFixed" % name], r["color%sFixedDim" % name] = tone(x, 90), tone(x, 80)
        r["colorOn%sFixed" % name], r["colorOn%sFixedVariant" % name] = tone(x, 10), tone(x, 30)
    return r

# Wallpaper colours: system palettes, tone -> resource suffix ((100 - tone) * 10).
def system_roles(mode):
    # The recipe is evaluated symbolically by temporarily replacing tone().
    global tone
    real = tone
    steps = [0, 10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000]
    def sym(hc, t):
        c = hc[1]
        if hc[0] == 29: return real(hc, t)
        pal = "accent2" if c == .05 else "neutral1" if c == .022 else "neutral2" if c == .035 else "accent3" if c == .09 else "accent1"
        if mode == "Black" and pal == "neutral1" and t < 20: return real((hc[0], .004), t)
        want = (100 - t) * 10
        return "@android:color/system_%s_%d" % (pal, min(steps, key=lambda x: abs(x - want)))
    tone = sym
    try: r = roles(0x6750A4, mode)
    finally: tone = real
    # The 13-step system palettes are too coarse for tonal surfaces; res/color-v31 holds the in-between tones.
    if mode != "Light":
        if mode == "Dark":
            r["colorSurfaceContainerLow"] = "@color/yolo_system_dark_low"
            r["colorSurfaceContainer"] = "@color/yolo_system_dark"
            r["colorSurfaceContainerHigh"] = "@color/yolo_system_dark_high"
            r["colorSurfaceContainerHighest"] = r["colorSurfaceVariant"] = "@color/yolo_system_dark_highest"
    else:
        r["colorSurfaceContainerLow"] = "@color/yolo_system_light_low"
        r["colorSurfaceContainer"] = "@color/yolo_system_light"
        r["colorSurfaceContainerHigh"] = "@color/yolo_system_light_high"
        r["colorSurfaceContainerHighest"] = r["colorSurfaceVariant"] = "@color/yolo_system_light_highest"
    return r

HEAD = '<?xml version="1.0" encoding="utf-8"?>\n<!-- Generated by tools/gen_themes.py. Do not edit by hand. -->\n<resources xmlns:android="http://schemas.android.com/apk/res/android">\n'
def style(name, parent, items=None):
    if not items: return '    <style name="%s" parent="%s" />\n' % (name, parent)
    return '    <style name="%s" parent="%s">\n%s    </style>\n' % (
        name, parent, "".join('        <item name="%s">%s</item>\n' % kv for kv in items.items()))
def write(d, name, body):
    os.makedirs(os.path.join(OUT, d), exist_ok=True)
    with open(os.path.join(OUT, d, name), "w") as f: f.write(HEAD + body + "</resources>\n")

day, night, v31 = "", "", ""
names = [n for n, _ in PRESETS] + ["System"]
for n, seed in PRESETS:
    for m in ("Light", "Dark", "Black"):
        day += style("Theme.Yolo.%s.%s" % (n, m), "Theme.Thunderbird." + ("Light" if m == "Light" else "Dark"), roles(seed, m))
for m in ("Light", "Dark", "Black"):
    day += style("Theme.Yolo.System." + m, "Theme.Yolo.Violet." + m)
    v31 += style("Theme.Yolo.System." + m, "Theme.Thunderbird." + ("Light" if m == "Light" else "Dark"), system_roles(m))
for n in names:
    day += style("Theme.Yolo.%s.DayNight" % n, "Theme.Yolo.%s.Light" % n)
    day += style("Theme.Yolo.%s.DayNightBlack" % n, "Theme.Yolo.%s.Light" % n)
    night += style("Theme.Yolo.%s.DayNight" % n, "Theme.Yolo.%s.Dark" % n)
    night += style("Theme.Yolo.%s.DayNightBlack" % n, "Theme.Yolo.%s.Black" % n)
write("values", "yolo_themes.xml", day)
write("values-night", "yolo_themes.xml", night)
write("values-v31", "yolo_themes.xml", v31)

KT = "app-thunderbird/src/main/kotlin/net/thunderbird/android/provider/YoloThemes.kt"
with open(KT, "w") as f:
    f.write("""package net.thunderbird.android.provider

import androidx.annotation.StyleRes
import net.thunderbird.android.R
import org.pyfold.yolomail.core.YoloAccent

// Generated by tools/gen_themes.py. Do not edit by hand.
internal class YoloThemes(
    @param:StyleRes val light: Int,
    @param:StyleRes val dark: Int,
    @param:StyleRes val black: Int,
    @param:StyleRes val dayNight: Int,
    @param:StyleRes val dayNightBlack: Int,
) {
    companion object {
        fun of(accent: YoloAccent): YoloThemes = when (accent) {
""")
    for n in names:
        f.write("            YoloAccent.%s -> YoloThemes(\n" % n)
        for m in ("Light", "Dark", "Black", "DayNight", "DayNightBlack"):
            f.write("                R.style.Theme_Yolo_%s_%s,\n" % (n, m))
        f.write("            )\n\n")
    f.seek(f.tell() - 1)
    f.write("        }\n    }\n}\n")
