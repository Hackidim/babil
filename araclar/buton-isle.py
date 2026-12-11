#!/usr/bin/env python3
"""
Babil — ChatGPT butonlarini oyuna hazirlar.

Ozellikler:
  • Siyah/duz zeminli butonlardan zemini siler (alpha)
  • Kenar bosluklarini kirpar (trim)
  • Makul boyuta indirir, WebP'ye cevirir
  • Hangi dosyanin ne oldugunu icerige gore tahmin eder

Uretilen: app/src/main/res/drawable-nodpi/btn_<ad>.webp
"""

import os

import numpy as np
from PIL import Image

PROJE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
GELEN = os.path.join(PROJE, "magaza", "gelen", "buton-yeni")
NODPI = os.path.join(PROJE, "app", "src", "main", "res", "drawable-nodpi")

# Ad tahmini: dosya adinda gecen anahtar kelime -> kaynak adi
AD_ANAHTARLARI = [
    ("basla", "basla"),
    ("logo", "logo"),
    ("title", "logo"),
    ("menu_background", "arkaplan_menu"),
    ("background", "arkaplan_menu"),
    ("gorev", "gorevler"),
    ("tema", "temalar"),
    ("iyi", "en_iyiler"),
    ("istatistik", "istatistik"),
    ("magaza", "magaza"),
    ("ayar", "ayarlar"),
]


def hedef_ad(dosya):
    d = dosya.lower()
    for anahtar, ad in AD_ANAHTARLARI:
        if anahtar in d:
            return ad
    return None


def zemin_sil(img):
    """
    Kose piksellerinden zemin rengini tahmin et; o renge yakin pikselleri
    saydam yap. Kenar yumusatma icin alfa gecisi uygular.
    """
    rgba = np.array(img.convert("RGBA")).astype(np.float32)
    h, w = rgba.shape[:2]

    # Dort koseden ornek
    kose = np.array([
        rgba[2, 2, :3], rgba[2, w - 3, :3],
        rgba[h - 3, 2, :3], rgba[h - 3, w - 3, :3],
    ])
    zemin = kose.mean(axis=0)

    # Zemin karanlik mi? (siyah/beyaz ayrimi)
    parlak = zemin.mean()
    if parlak > 235:      # beyaz zemin
        esik = 28.0
    elif parlak < 25:     # siyah zemin
        esik = 22.0
    else:
        esik = 12.0       # zaten saydam olabilir

    # Her pikselin zemin rengine uzakligi
    fark = np.linalg.norm(rgba[:, :, :3] - zemin, axis=2)

    # Alfa: esik altinda tamamen saydam, esik..esik*2 arasi yumusak gecis
    alfa = np.clip((fark - esik) / max(esik, 1.0), 0.0, 1.0)
    yeni_alfa = np.minimum(rgba[:, :, 3], alfa * 255.0)

    rgba[:, :, 3] = yeni_alfa
    return Image.fromarray(rgba.astype(np.uint8), "RGBA")


def kirp(img, esik=8):
    """Saydam kenar bosluklarini kirp."""
    a = np.array(img)[:, :, 3]
    satirlar = np.where(a.max(axis=1) > esik)[0]
    sutunlar = np.where(a.max(axis=0) > esik)[0]
    if len(satirlar) == 0 or len(sutunlar) == 0:
        return img
    return img.crop((
        int(sutunlar[0]), int(satirlar[0]),
        int(sutunlar[-1]) + 1, int(satirlar[-1]) + 1,
    ))


def isle(dosya, rapor):
    ad = hedef_ad(dosya)
    if ad is None:
        rapor.append(f"  ATLANDI (ad tahmin edilemedi): {dosya}")
        return

    yol = os.path.join(GELEN, dosya)
    img = Image.open(yol)
    ow, oh = img.size

    if ad == "arkaplan_menu":
        # Arka plan: saydamlik yok, dogrudan boyutlandir
        son = img.convert("RGB").resize((1080, 2400), Image.LANCZOS)
        cikti = os.path.join(NODPI, "arkaplan_menu.webp")
        son.save(cikti, "WEBP", quality=92, method=6)
        kb = os.path.getsize(cikti) / 1024
        rapor.append(f"  → arkaplan_menu.webp  {ow}x{oh} -> 1080x2400  {kb:.0f}KB")
        return

    # Buton / logo: zemini sil + kirp
    calisma = img.convert("RGBA")
    # Zaten saydam mi?
    a = np.array(calisma)[:, :, 3]
    if a.min() > 250:
        # Tamamen opak -> zemin sil
        calisma = zemin_sil(calisma)
        islem = "zemin silindi"
    else:
        islem = "saydam (korundu)"

    calisma = kirp(calisma)

    # Boyut: genislik en fazla 900 (butonlar), logo icin 1000
    maks = 1000 if ad == "logo" else 900
    cw, ch = calisma.size
    if cw > maks:
        o = maks / cw
        calisma = calisma.resize((maks, max(1, int(ch * o))), Image.LANCZOS)

    cikti = os.path.join(NODPI, f"btn_{ad}.webp")
    calisma.save(cikti, "WEBP", quality=92, method=6)
    kb = os.path.getsize(cikti) / 1024
    rapor.append(
        f"  → btn_{ad}.webp  {ow}x{oh} -> {calisma.size[0]}x{calisma.size[1]}  "
        f"{kb:.0f}KB  ({islem})"
    )


def main():
    os.makedirs(NODPI, exist_ok=True)
    rapor = []
    print("▶ Butonlar isleniyor...")
    for f in sorted(os.listdir(GELEN)):
        if not f.lower().endswith((".png", ".jpg", ".jpeg", ".webp")):
            continue
        try:
            isle(f, rapor)
        except Exception as e:
            rapor.append(f"  HATA {f}: {e}")
    print("\n".join(rapor))
    toplam = sum(os.path.getsize(os.path.join(NODPI, f))
                 for f in os.listdir(NODPI) if f.startswith("btn_")) / 1024
    print(f"\n✅ buton toplami: {toplam:.0f} KB")


if __name__ == "__main__":
    main()
