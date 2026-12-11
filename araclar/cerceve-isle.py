#!/usr/bin/env python3
"""
Babil — cerceve gorsellerini 9-slice icin hazirlar.

Ham cerceveler 2048x768 gibi cok genis. Buton olarak kullanilirken
hedef genislik ~900px, yukseklik ~110px. Bu yuzden her cerceveyi
makul bir taban boyuta indirir ve 9-slice kenar kalinligini olcer.

Uretilen: app/src/main/res/drawable-nodpi/cerceve_<ad>.webp
Rapor: kenar kalinliklari (Kotlin tarafinda kullanilacak)
"""

import os

import numpy as np
from PIL import Image

PROJE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
GELEN = os.path.join(PROJE, "magaza", "gelen", "serceve")
NODPI = os.path.join(PROJE, "app", "src", "main", "res", "drawable-nodpi")

# Hedef taban boyutlar (9-slice icin yeterli, APK'yi sismez)
HEDEFLER = {
    "buton_1": (900, 300),
    "buton_2": (900, 340),
    "buton_3": (900, 340),
    "buton_4": (900, 340),
    "buton_5": (900, 340),
    "buton_6": (900, 340),
    "panel": (720, 720),
    "rozet": (600, 200),
    "bolucu": (700, 240),
}


def kaynak_adi(ad):
    ad = ad.lower().replace(" (", "_").replace(")", "").replace(" ", "_")
    return "".join(c if (c.isalnum() or c == "_") else "_" for c in ad)


def kenar_olc(a):
    """Dort taraftaki cerceve kalinligini olcer (saydam olmayan icerik)."""
    h, w = a.shape
    orta_x, orta_y = w // 2, h // 2

    sutun = a[:, orta_x]
    opak = np.where(sutun > 30)[0]
    ust = int(opak[0]) if len(opak) else 0
    alt = int(h - opak[-1]) if len(opak) else 0

    satir = a[orta_y, :]
    opak2 = np.where(satir > 30)[0]
    sol = int(opak2[0]) if len(opak2) else 0
    sag = int(w - opak2[-1]) if len(opak2) else 0

    # 9-slice tek kenar degeri ister: en buyuk kenari al
    return max(ust, alt, sol, sag, 8)


def main():
    os.makedirs(NODPI, exist_ok=True)
    print("▶ Cerceveler isleniyor...")
    rapor = []

    for dosya in sorted(os.listdir(GELEN)):
        if not dosya.lower().endswith(".png"):
            continue
        ham_ad = os.path.splitext(dosya)[0]
        ad = kaynak_adi(ham_ad)
        yol = os.path.join(GELEN, dosya)

        img = Image.open(yol).convert("RGBA")
        ow, oh = img.size

        # Hedef taban boyut
        hedef = HEDEFLER.get(ad, (900, 340))

        # Orani koru: hedefin icinde en buyuk sigacak sekilde kucult
        olcek = min(hedef[0] / ow, hedef[1] / oh, 1.0)
        nw, nh = max(1, int(ow * olcek)), max(1, int(oh * olcek))
        kucuk = img.resize((nw, nh), Image.LANCZOS)

        hedef_yol = os.path.join(NODPI, f"cerceve_{ad}.webp")
        kucuk.save(hedef_yol, "WEBP", quality=90, method=6)

        # Kenar olcumu kucuk gorsel uzerinde
        kenar = kenar_olc(np.array(kucuk)[:, :, 3])
        boyut = os.path.getsize(hedef_yol) / 1024

        rapor.append({
            "ad": ad,
            "kaynak": f"{ow}x{oh}",
            "hedef": f"{nw}x{nh}",
            "kenar": kenar,
            "kb": round(boyut),
        })
        print(f"  cerceve_{ad}.webp  {nw}x{nh}  kenar={kenar}px  {boyut:.0f}KB")

    # Kotlin icin kenar degerlerini dosyaya yaz
    print("\n=== KOTLIN ICIN KENAR DEGERLERI ===")
    for r in rapor:
        print(f"    \"{r['ad']}\" -> {r['kenar']},")


if __name__ == "__main__":
    main()
