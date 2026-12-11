#!/usr/bin/env python3
"""
Babil — gelen gorselleri oyuna hazirlar.

magaza/gelen/ altindaki ham gorselleri isler:
  • arkaplan/ : 9:20'ye (telefon orani) cover-fit, 1080x2400, WebP
  • serceve/  : 9-slice kenar olcusu olcer, PNG olarak kopyalar
  • blok/     : saydam PNG, 768x256 normalizasyon
  • ikon/     : 256x256 saydam PNG
  • sus/      : saydam PNG, en fazla 1024 yuksek
  • kare/     : 512x512 tileable kontrolu

Kullanim:
  python3 araclar/varlik-isle.py            # hepsini isle
  python3 araclar/varlik-isle.py arkaplan   # sadece bir kategori
  python3 araclar/varlik-isle.py --rapor    # sadece rapor ver
"""

import os
import sys

from PIL import Image

PROJE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
GELEN = os.path.join(PROJE, "magaza", "gelen")
RES = os.path.join(PROJE, "app", "src", "main", "res")
NODPI = os.path.join(RES, "drawable-nodpi")
ISLENMIS = os.path.join(PROJE, "magaza", "islenmis")

# Telefon orani (Redmi Note 13 Pro: 1220x2712)
HEDEF_GEN, HEDEF_YUK = 1080, 2400

UZANTILAR = (".png", ".jpg", ".jpeg", ".webp")


def gorseller(klasor):
    yol = os.path.join(GELEN, klasor)
    if not os.path.isdir(yol):
        return []
    return sorted(
        os.path.join(yol, d)
        for d in os.listdir(yol)
        if d.lower().endswith(UZANTILAR) and not d.startswith(".")
    )


def cover_fit(img, gen, yuk):
    """Orani bozmadan doldur, fazlasini ortadan kirp."""
    ow, oh = img.size
    olcek = max(gen / ow, yuk / oh)
    nw, nh = int(round(ow * olcek)), int(round(oh * olcek))
    img = img.resize((nw, nh), Image.LANCZOS)
    sol = (nw - gen) // 2
    ust = (nh - yuk) // 2
    return img.crop((sol, ust, sol + gen, ust + yuk))


def arkaplan_isle(yol, rapor):
    ad = kaynak_adi(yol)
    img = Image.open(yol).convert("RGB")
    ow, oh = img.size
    oran = ow / oh

    # 9:16 civari mi?
    hedef_oran = HEDEF_GEN / HEDEF_YUK
    kirpma = abs(oran - hedef_oran) / hedef_oran * 100

    sonuc = cover_fit(img, HEDEF_GEN, HEDEF_YUK)
    hedef = os.path.join(NODPI, f"arkaplan_{ad}.webp")
    os.makedirs(NODPI, exist_ok=True)
    sonuc.save(hedef, "WEBP", quality=88, method=6)
    boyut = os.path.getsize(hedef) / 1024

    rapor.append(
        f"  arkaplan/{ad}: {ow}x{oh} -> {HEDEF_GEN}x{HEDEF_YUK} "
        f"({boyut:.0f} KB, kirpma %{kirpma:.0f})"
    )
    return hedef


def saydam_mi(img):
    if img.mode not in ("RGBA", "LA"):
        return False
    alpha = img.convert("RGBA").getchannel("A")
    return alpha.getextrema()[0] < 250


def kaynak_adi(yol):
    """Android kaynak adi: sadece a-z, 0-9, alt cizgi."""
    ad = os.path.splitext(os.path.basename(yol))[0].lower()
    return "".join(c if (c.isalnum() or c == "_") else "_" for c in ad)


def blok_isle(yol, rapor):
    ad = kaynak_adi(yol)
    img = Image.open(yol).convert("RGBA")
    ow, oh = img.size
    saydam = saydam_mi(img)

    # Blok dokusu: yukseklik 256 olsun (genislik orana gore).
    # 3D ust yuz icin ust %12 bosluk birakilir; cizim katmani orayi kapatir.
    hedef_yuk = 256
    nw = int(round(ow * hedef_yuk / oh))
    img = img.resize((nw, hedef_yuk), Image.LANCZOS)
    hedef = os.path.join(NODPI, f"blok_{ad}.webp")
    os.makedirs(NODPI, exist_ok=True)
    img.save(hedef, "WEBP", quality=88, method=6)
    boyut = os.path.getsize(hedef) / 1024
    uyari = "" if saydam else "  ⚠ SAYDAM DEGIL"
    rapor.append(f"  blok/{ad}: {ow}x{oh} -> {img.size[0]}x{img.size[1]} ({boyut:.0f} KB){uyari}")
    return hedef


def ikon_isle(yol, rapor):
    ad = kaynak_adi(yol)
    img = Image.open(yol).convert("RGBA")
    ow, oh = img.size
    saydam = saydam_mi(img)
    img = img.resize((256, 256), Image.LANCZOS)
    hedef = os.path.join(NODPI, f"ikon_{ad}.webp")
    img.save(hedef, "WEBP", quality=92, method=6)
    uyari = "" if saydam else "  ⚠ SAYDAM DEGIL"
    rapor.append(f"  ikon/{ad}: {ow}x{oh} -> 256x256{uyari}")
    return hedef


def serceve_isle(yol, rapor):
    """9-slice: kenar kalinligini tahmin eder (saydam olmayan alan)."""
    ad = os.path.splitext(os.path.basename(yol))[0]
    img = Image.open(yol).convert("RGBA")
    ow, oh = img.size

    # Kenar kalinligi: disaridan ice dogru saydam olmayan ilk serit
    px = img.load()
    kenar = 0
    for x in range(min(ow, oh) // 3):
        if any(px[x, y][3] > 40 for y in range(0, oh, max(1, oh // 40))):
            kenar = x
        else:
            break
    kenar = max(8, min(kenar, min(ow, oh) // 3))

    hedef = os.path.join(NODPI, f"cerceve_{ad}.webp")
    img.save(hedef, "WEBP", quality=92, method=6)
    rapor.append(
        f"  serceve/{ad}: {ow}x{oh}, tahmini kenar {kenar}px "
        f"(9-slice icin Esnetik.kenar ayarla)"
    )
    return hedef


def sus_isle(yol, rapor):
    ad = kaynak_adi(yol)
    img = Image.open(yol).convert("RGBA")
    ow, oh = img.size
    saydam = saydam_mi(img)
    if oh > 1024:
        img = img.resize((int(round(ow * 1024 / oh)), 1024), Image.LANCZOS)
    hedef = os.path.join(NODPI, f"sus_{ad}.webp")
    img.save(hedef, "WEBP", quality=90, method=6)
    uyari = "" if saydam else "  ⚠ SAYDAM DEGIL"
    rapor.append(f"  sus/{ad}: {ow}x{oh} -> {img.size[0]}x{img.size[1]}{uyari}")
    return hedef


def kare_isle(yol, rapor):
    ad = kaynak_adi(yol)
    img = Image.open(yol).convert("RGB")
    ow, oh = img.size
    kucuk = img.resize((512, 512), Image.LANCZOS)
    hedef = os.path.join(NODPI, f"doku_{ad}.webp")
    kucuk.save(hedef, "WEBP", quality=86, method=6)
    rapor.append(f"  kare/{ad}: {ow}x{oh} -> 512x512")
    return hedef


ISLEYICILER = {
    "arkaplan": arkaplan_isle,
    "blok": blok_isle,
    "ikon": ikon_isle,
    "serceve": serceve_isle,
    "sus": sus_isle,
    "kare": kare_isle,
}


def main():
    argumanlar = [a for a in sys.argv[1:] if not a.startswith("--")]
    sadece_rapor = "--rapor" in sys.argv

    os.makedirs(NODPI, exist_ok=True)
    rapor = []

    kategoriler = argumanlar if argumanlar else list(ISLEYICILER.keys())

    for kat in kategoriler:
        isleyici = ISLEYICILER.get(kat)
        if not isleyici:
            print(f"Bilinmeyen kategori: {kat}")
            continue
        dosyalar = gorseller(kat)
        if not dosyalar:
            continue
        if not sadece_rapor:
            rapor.append(f"[{kat}] {len(dosyalar)} dosya")
        for d in dosyalar:
            try:
                if sadece_rapor:
                    img = Image.open(d)
                    rapor.append(f"  {kat}/{os.path.basename(d)}: {img.size[0]}x{img.size[1]} {img.mode}")
                else:
                    isleyici(d, rapor)
            except Exception as e:
                rapor.append(f"  HATA {os.path.basename(d)}: {e}")

    if not rapor:
        print("▶ Islenecek gorsel yok. magaza/gelen/<kategori>/ altina koy.")
        return

    print("\n".join(rapor))
    if not sadece_rapor:
        toplam = sum(
            os.path.getsize(os.path.join(NODPI, f))
            for f in os.listdir(NODPI)
            if f.endswith(".webp")
        ) / 1024
        print(f"\n✅ drawable-nodpi toplam: {toplam:.0f} KB")


if __name__ == "__main__":
    main()
