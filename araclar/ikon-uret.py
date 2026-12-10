#!/usr/bin/env python3
"""Babil ikonlarini harici kutuphane olmadan uretir (saf Python PNG yazici)."""

import math
import os
import struct
import zlib

KOK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(KOK, "app", "src", "main", "res")
DEPO = os.path.join(KOK, "magaza")


# ---------------------------------------------------------------- PNG yazici
def png_yaz(yol, W, H, buf):
    ham = bytearray()
    for y in range(H):
        ham.append(0)
        taban = y * W * 4
        for x in range(W):
            i = taban + x * 4
            r = int(max(0.0, min(1.0, buf[i])) * 255 + 0.5)
            g = int(max(0.0, min(1.0, buf[i + 1])) * 255 + 0.5)
            b = int(max(0.0, min(1.0, buf[i + 2])) * 255 + 0.5)
            a = int(max(0.0, min(1.0, buf[i + 3])) * 255 + 0.5)
            ham += bytes((r, g, b, a))

    def parca(tur, veri):
        c = struct.pack(">I", len(veri))
        c += tur + veri
        c += struct.pack(">I", zlib.crc32(tur + veri) & 0xFFFFFFFF)
        return c

    png = b"\x89PNG\r\n\x1a\n"
    png += parca(b"IHDR", struct.pack(">IIBBBBB", W, H, 8, 6, 0, 0, 0))
    png += parca(b"IDAT", zlib.compress(bytes(ham), 9))
    png += parca(b"IEND", b"")
    os.makedirs(os.path.dirname(yol), exist_ok=True)
    with open(yol, "wb") as f:
        f.write(png)


# ---------------------------------------------------------------- cizim
def yeni_buf(W):
    return [0.0] * (W * W * 4)


def piksel_kar(buf, W, x, y, r, g, b, a):
    if a <= 0.0 or x < 0 or y < 0 or x >= W or y >= W:
        return
    i = (y * W + x) * 4
    ar = buf[i + 3]
    yeni_a = a + ar * (1.0 - a)
    if yeni_a <= 0.0:
        return
    buf[i] = (r * a + buf[i] * ar * (1.0 - a)) / yeni_a
    buf[i + 1] = (g * a + buf[i + 1] * ar * (1.0 - a)) / yeni_a
    buf[i + 2] = (b * a + buf[i + 2] * ar * (1.0 - a)) / yeni_a
    buf[i + 3] = yeni_a


def sdf_rrect(px, py, cx, cy, hw, hh, r):
    dx = abs(px - cx) - (hw - r)
    dy = abs(py - cy) - (hh - r)
    ax = max(dx, 0.0)
    ay = max(dy, 0.0)
    return math.hypot(ax, ay) + min(max(dx, dy), 0.0) - r


def rrect(buf, W, x0, y0, x1, y1, yaricap, renk, alfa=1.0):
    cx = (x0 + x1) / 2.0
    cy = (y0 + y1) / 2.0
    hw = (x1 - x0) / 2.0
    hh = (y1 - y0) / 2.0
    r = min(yaricap, hw, hh)
    for y in range(max(0, int(y0) - 2), min(W, int(y1) + 3)):
        for x in range(max(0, int(x0) - 2), min(W, int(x1) + 3)):
            d = sdf_rrect(x + 0.5, y + 0.5, cx, cy, hw, hh, r)
            k = 0.5 - d
            if k > 0.0:
                piksel_kar(buf, W, x, y, renk[0], renk[1], renk[2],
                           min(1.0, k) * alfa)


def daire(buf, W, cx, cy, yaricap, renk, alfa=1.0):
    x0 = max(0, int(cx - yaricap) - 2)
    x1 = min(W, int(cx + yaricap) + 3)
    y0 = max(0, int(cy - yaricap) - 2)
    y1 = min(W, int(cy + yaricap) + 3)
    for y in range(y0, y1):
        for x in range(x0, x1):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy) - yaricap
            k = 0.5 - d
            if k > 0.0:
                piksel_kar(buf, W, x, y, renk[0], renk[1], renk[2], min(1.0, k) * alfa)


def arka_plan(buf, W):
    """Gece gokyuzu: capraz gradyan + hafif parlaklik + yildizlar."""
    ust = (0.063, 0.039, 0.118)
    orta = (0.231, 0.106, 0.306)
    alt = (0.369, 0.157, 0.314)

    for y in range(W):
        for x in range(W):
            t = (x * 0.25 + y * 0.75) / W
            if t < 0.55:
                k = t / 0.55
                c = tuple(ust[i] + (orta[i] - ust[i]) * k for i in range(3))
            else:
                k = (t - 0.55) / 0.45
                c = tuple(orta[i] + (alt[i] - orta[i]) * k for i in range(3))
            # alt tarafta hafif isik
            parlak = 1.0 + 0.55 * max(0.0, (y / W) - 0.55)
            i = (y * W + x) * 4
            buf[i] = min(1.0, c[0] * parlak)
            buf[i + 1] = min(1.0, c[1] * parlak)
            buf[i + 2] = min(1.0, c[2] * parlak)
            buf[i + 3] = 1.0

    # yildizlar (sabit tohumlu sözde rastgele)
    tohum = 20261210

    def rnd():
        nonlocal tohum
        tohum = (tohum * 1103515245 + 12345) & 0x7FFFFFFF
        return tohum / 0x7FFFFFFF

    for _ in range(48):
        sx = rnd() * W
        sy = rnd() * W * 0.72
        boy = 0.5 + rnd() * 1.6
        daire(buf, W, sx, sy, boy * (W / 512.0),
              (1.0, 1.0, 1.0), 0.10 + rnd() * 0.35)


def kule(buf, W, olcek=1.0, kaydir_y=0.0):
    """Ziggurat: bes kademeli Babil kulesi."""
    m = W / 512.0 * olcek

    def K(x):
        return W / 2.0 + (x - 0.5) * W * olcek

    def Y(y):
        return W / 2.0 + (y - 0.5) * W * olcek + kaydir_y

    # arkasindaki isik
    daire(buf, W, W / 2.0, Y(0.58), W * 0.34 * olcek, (1.0, 0.77, 0.26), 0.10)
    daire(buf, W, W / 2.0, Y(0.58), W * 0.24 * olcek, (1.0, 0.85, 0.45), 0.10)

    # (genislik orani, ust, alt, renk)
    kademeler = [
        (0.380, 0.700, 0.800, (0.937, 0.635, 0.145)),
        (0.320, 0.600, 0.700, (0.973, 0.694, 0.196)),
        (0.260, 0.500, 0.600, (0.984, 0.749, 0.267)),
        (0.200, 0.400, 0.500, (0.992, 0.796, 0.353)),
        (0.140, 0.310, 0.400, (1.000, 0.851, 0.451)),
    ]

    for i, (gen, ust, alt, renk) in enumerate(kademeler):
        x0 = K(0.5 - gen / 2.0)
        x1 = K(0.5 + gen / 2.0)
        y0 = Y(ust)
        y1 = Y(alt)
        rrect(buf, W, x0, y0, x1, y1, 7.0 * m, renk, 1.0)
        # ust isik seridi
        parlak = tuple(min(1.0, c + 0.20) for c in renk)
        rrect(buf, W, x0 + 3 * m, y0 + 3 * m, x1 - 3 * m,
              y0 + (y1 - y0) * 0.34, 4.0 * m, parlak, 0.85)
        # alt golge
        rrect(buf, W, x0 + 2 * m, y1 - (y1 - y0) * 0.22, x1 - 2 * m, y1 - 2 * m,
              3.0 * m, (0.35, 0.16, 0.05), 0.35)

    # en ustteki tapinak kapisi
    kapı_x0 = K(0.5 - 0.028)
    kapı_x1 = K(0.5 + 0.028)
    rrect(buf, W, kapı_x0, Y(0.352), kapı_x1, Y(0.400), 3.0 * m,
          (0.24, 0.11, 0.04), 0.75)


# ---------------------------------------------------------------- uretim
def uret():
    # 1) Normal (eski Android) ikonlar
    boyutlar = {
        "mipmap-mdpi": 48,
        "mipmap-hdpi": 72,
        "mipmap-xhdpi": 96,
        "mipmap-xxhdpi": 144,
        "mipmap-xxxhdpi": 192,
    }
    for klasor, boy in boyutlar.items():
        buf = yeni_buf(boy)
        arka_plan(buf, boy)
        kule(buf, boy, 0.92)
        png_yaz(os.path.join(RES, klasor, "ic_launcher.png"), boy, boy, buf)
        print(f"  {klasor}/ic_launcher.png ({boy}px)")

    # 2) Adaptive ikon katmanlari (108dp = 432px)
    boy = 432
    # arka plan (tam dolu)
    buf = yeni_buf(boy)
    arka_plan(buf, boy)
    png_yaz(os.path.join(RES, "drawable-nodpi", "ic_launcher_arka.png"), boy, boy, buf)
    print("  drawable-nodpi/ic_launcher_arka.png")

    # on plan (seffaf, guvenli alanda ~%62)
    buf = yeni_buf(boy)
    kule(buf, boy, 0.62)
    png_yaz(os.path.join(RES, "drawable-nodpi", "ic_launcher_on.png"), boy, boy, buf)
    print("  drawable-nodpi/ic_launcher_on.png")

    # 3) Magaza ikonu 512x512
    buf = yeni_buf(512)
    arka_plan(buf, 512)
    kule(buf, 512, 0.92)
    png_yaz(os.path.join(DEPO, "ikon-512.png"), 512, 512, buf)
    print("  magaza/ikon-512.png (512px)")


if __name__ == "__main__":
    print("▶ Ikonlar uretiliyor...")
    uret()
    print("✅ Bitti.")
