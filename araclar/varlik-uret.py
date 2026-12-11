#!/usr/bin/env python3
"""
Babil — gorsel varlik uretimi.

Bant 0 (sicak col / gun batimi) paletiyle:
  • doku_bant0..4.png   — 128x128 arka plan dokusu (gradyan + piksel gurultu)
  • piksel_cerceve.png  — 24x24 9-slice kaynak (panel cercevesi)
  • ziggurat.png        — menu/ikon icin 5 kademeli siluet
  • ikon                — mipmap boyutlari + magaza ikonu

Kullanim: python3 araclar/varlik-uret.py
"""

import os
import random

from PIL import Image, ImageDraw, ImageFilter

PROJE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(PROJE, "app", "src", "main", "res")
DEPO = os.path.join(PROJE, "magaza")
NODPI = os.path.join(RES, "drawable-nodpi")

# Bant paleti (BantPaleti.kt ile birebir)
BANTLAR = [
    dict(zemin="#6B3410", ufuk="#C2703A", gok="#E8A857"),
    dict(zemin="#5A2A1E", ufuk="#A34A34", gok="#D97E4E"),
    dict(zemin="#3E1E2C", ufuk="#7A3A45", gok="#B85A66"),
    dict(zemin="#221338", ufuk="#45225A", gok="#6B3A72"),
    dict(zemin="#0B0616", ufuk="#1B1033", gok="#2A1137"),
]

ALTIN = "#FFC542"
ALTIN_PARLAK = "#FFF3C4"


def hex2rgb(h):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def lerp_renk(a, b, t):
    ca, cb = hex2rgb(a), hex2rgb(b)
    return tuple(int(ca[i] + (cb[i] - ca[i]) * t) for i in range(3))


# ---------------------------------------------------------------------------
# 1. Arka plan dokusu
# ---------------------------------------------------------------------------
def doku_bant(i, boy=128):
    """
    Bant renginde dikey gradyan + cok hafif piksel gurultu.

    Gurultu %4 opakliktadir: dokuyu hissettirir ama bloklari kirletmez.
    """
    b = BANTLAR[i]
    img = Image.new("RGB", (boy, boy))
    d = ImageDraw.Draw(img)

    # Ustten alta: gok -> ufuk -> zemin
    for y in range(boy):
        t = y / (boy - 1)
        if t < 0.62:
            renk = lerp_renk(b["gok"], b["ufuk"], t / 0.62)
        else:
            renk = lerp_renk(b["ufuk"], b["zemin"], (t - 0.62) / 0.38)
        d.line([(0, y), (boy, y)], fill=renk)

    # Piksel gurultu: 2x2 bloklar, sabit tohum
    r = random.Random(1000 + i)
    ust = img.convert("RGBA")
    katman = Image.new("RGBA", (boy, boy), (0, 0, 0, 0))
    dk = ImageDraw.Draw(katman)
    for _ in range(boy * 4):
        x = r.randrange(0, boy, 2)
        y = r.randrange(0, boy, 2)
        acik = r.random() > 0.5
        alfa = r.randint(6, 12)
        renk = (255, 255, 255, alfa) if acik else (0, 0, 0, alfa)
        dk.rectangle([x, y, x + 2, y + 2], fill=renk)

    sonuc = Image.alpha_composite(ust, katman).convert("RGB")
    yol = os.path.join(NODPI, f"doku_bant{i}.png")
    sonuc.save(yol, "PNG", optimize=True)
    print(f"   doku_bant{i}.png ({sonuc.size[0]}x{sonuc.size[1]})")
    return yol


# ---------------------------------------------------------------------------
# 2. Piksel cerceve (9-slice kaynagi)
# ---------------------------------------------------------------------------
def piksel_cerceve(boy=24, kenar=8, kalinlik=2):
    """
    9-slice kaynak. Kenar bolgesi [0,kenar] ve [boy-kenar, boy] esnetilmez.

    Katmanlar: dis koyu cizgi -> bosluk -> acik ic cizgi -> yari saydam dolgu.
    """
    img = Image.new("RGBA", (boy, boy), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    # Dolgu
    d.rectangle([0, 0, boy - 1, boy - 1], fill=(27, 16, 51, 235))

    # Dis cizgi (koyu)
    for k in range(kalinlik):
        d.rectangle([k, k, boy - 1 - k, boy - 1 - k], outline=(10, 6, 22, 255))

    # Ic cizgi (acik)
    for k in range(kalinlik + 1, kalinlik + 2):
        d.rectangle([k, k, boy - 1 - k, boy - 1 - k],
                    outline=(255, 255, 255, 40))

    yol = os.path.join(NODPI, "piksel_cerceve.png")
    img.save(yol, "PNG", optimize=True)
    print(f"   piksel_cerceve.png ({boy}x{boy}, kenar {kenar})")
    return yol


# ---------------------------------------------------------------------------
# 3. Ziggurat silueti
# ---------------------------------------------------------------------------
def ziggurat(boy, olcek=0.9, zemin_renk=None, gok_renkleri=None):
    """5 kademeli ziggurat. Seffaf zemin, sicak altin govde."""
    W = boy
    img = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    m = W * olcek / 1024.0
    merkez = W / 2.0

    def px(x):
        return merkez + (x - 512) * m

    def py(y):
        return merkez + (y - 528) * m

    # Kademeler: (yarim genislik, ust, alt)
    kademeler = [
        (312, 686, 800),
        (262, 572, 686),
        (212, 458, 572),
        (162, 344, 458),
        (112, 230, 344),
    ]

    # Anakütle maskesi
    maske = Image.new("L", (W, W), 0)
    dm = ImageDraw.Draw(maske)
    for hw, ust, alt in kademeler:
        dm.rectangle([px(512 - hw), py(ust), px(512 + hw), py(alt)], fill=255)

    # Altin govde: dikey gradyan
    govde = Image.new("RGB", (W, W))
    dg = ImageDraw.Draw(govde)
    y0, y1 = int(py(230)), int(py(800))
    for y in range(W):
        t = max(0.0, min(1.0, (y - y0) / max(1, y1 - y0)))
        dg.line([(0, y), (W, y)], fill=lerp_renk("#F0C070", "#8A4A0A", t))

    altin = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    altin.paste(govde, (0, 0), maske)

    # Kademe isik/golge seritleri
    d2 = ImageDraw.Draw(altin)
    for i, (hw, ust, alt) in enumerate(kademeler):
        # ust isik
        d2.rectangle(
            [px(512 - hw), py(ust), px(512 + hw), py(ust) + 18 * m],
            fill=(255, 240, 200, 190),
        )
        # alt golge
        d2.rectangle(
            [px(512 - hw), py(alt) - 14 * m, px(512 + hw), py(alt)],
            fill=(58, 24, 2, 170),
        )

    # --- Piksel kenarlari: her kademeye 1 "piksel" koyu kenar
    for hw, ust, alt in kademeler:
        k = max(2, int(6 * m))
        sol, sag = px(512 - hw), px(512 + hw)
        u, a = py(ust), py(alt)
        if u > W: u = W
        if a < 0: a = 0
        # sol/sag dikey
        d2.rectangle([sol, u, sol + k, a], fill=(70, 30, 4, 150))
        d2.rectangle([sag - k, u, sag, a], fill=(70, 30, 4, 150))
        # yatay alt kenar
        d2.rectangle([sol, a - k, sag, a], fill=(52, 20, 2, 190))

    # --- Kil dokusu: yatay derz cizgileri
    # (gercek piksel sanat: her kademede 1-2 derz)
    for hw, ust, alt in kademeler:
        sol, sag = px(512 - hw), px(512 + hw)
        u, a = py(ust), py(alt)
        yukseklik = a - u
        if yukseklik <= 0: continue
        for j in (0.42, 0.74):
            yy = u + yukseklik * j
            d2.rectangle([sol, yy, sag, yy + max(1, int(3 * m))],
                         fill=(88, 40, 6, 110))

    # Tapinak kapisi
    khw = 26
    d2.rectangle(
        [px(512 - khw), py(296), px(512 + khw), py(342)],
        fill=(38, 16, 4, 225),
    )

    img = Image.alpha_composite(img, altin)

    # Sicak isik: govdenin arkasinda
    isik = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    di = ImageDraw.Draw(isik)
    di.ellipse(
        [px(512 - 320), py(700) - 300 * m, px(512 + 320), py(700) + 300 * m],
        fill=(255, 168, 40, 70),
    )
    isik = isik.filter(ImageFilter.GaussianBlur(W * 0.05))
    sayfa = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    sayfa = Image.alpha_composite(sayfa, isik)
    sayfa = Image.alpha_composite(sayfa, img)
    return sayfa


# ---------------------------------------------------------------------------
# 4. Zeminli ikon (sosyal medya / launcher)
# ---------------------------------------------------------------------------
def ikon(boy, olcek=0.98):
    """Bant 0 gokyuzu + ziggurat."""
    img = Image.new("RGB", (boy, boy))
    d = ImageDraw.Draw(img)

    # Dikey gradyan: gok -> ufuk -> zemin
    for y in range(boy):
        t = y / (boy - 1)
        if t < 0.55:
            renk = lerp_renk("#D98940", "#A85426", t / 0.55)
        else:
            renk = lerp_renk("#A85426", "#4A2208", (t - 0.55) / 0.45)
        d.line([(0, y), (boy, y)], fill=renk)

    # Ufuk isigi
    parlak = Image.new("RGBA", (boy, boy), (0, 0, 0, 0))
    dp = ImageDraw.Draw(parlak)
    dp.ellipse(
        [-boy * 0.3, boy * 0.38, boy * 1.3, boy * 1.05],
        fill=(255, 190, 90, 130),
    )
    parlak = parlak.filter(ImageFilter.GaussianBlur(boy * 0.10))
    img = Image.alpha_composite(img.convert("RGBA"), parlak)

    z = ziggurat(boy, olcek)
    img = Image.alpha_composite(img, z)

    return img.convert("RGB")


def main():
    os.makedirs(NODPI, exist_ok=True)
    os.makedirs(DEPO, exist_ok=True)

    print("▶ Arka plan dokulari...")
    for i in range(5):
        doku_bant(i)

    print("▶ Piksel cerceve...")
    piksel_cerceve()

    print("▶ Ziggurat silueti...")
    z = ziggurat(432, 0.70)
    z.save(os.path.join(NODPI, "ziggurat.png"), "PNG", optimize=True)
    print("   ziggurat.png (432x432)")

    print("▶ Launcher ikonlari...")
    boyutlar = {
        "mipmap-mdpi": 48,
        "mipmap-hdpi": 72,
        "mipmap-xhdpi": 96,
        "mipmap-xxhdpi": 144,
        "mipmap-xxxhdpi": 192,
    }
    for klasor, boy in boyutlar.items():
        ic = ikon(boy)
        hedef = os.path.join(RES, klasor, "ic_launcher.png")
        ic.save(hedef, "PNG", optimize=True)
        ic.save(os.path.join(RES, klasor, "ic_launcher_round.png"), "PNG", optimize=True)
        print(f"   {klasor}/ic_launcher.png ({boy}px)")

    # Adaptive katmanlar
    print("▶ Adaptive ikon katmanlari...")
    arka = ikon(432, 0.0)          # sadece gokyuzu
    arka.save(os.path.join(NODPI, "ic_launcher_arka.png"), "PNG", optimize=True)
    on = ziggurat(432, 0.68)
    on.save(os.path.join(NODPI, "ic_launcher_on.png"), "PNG", optimize=True)
    print("   ic_launcher_arka.png + ic_launcher_on.png")

    print("▶ Magaza ikonu...")
    b = ikon(512, 0.98)
    b.save(os.path.join(DEPO, "ikon-512.png"), "PNG", optimize=True)
    print("   magaza/ikon-512.png (512px)")

    print("✅ Varliklar hazir.")


if __name__ == "__main__":
    main()
