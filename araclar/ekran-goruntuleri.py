#!/usr/bin/env python3
"""
Babil — magaza ekran goruntuleri.

Oyunun Compose Canvas cizimini (OyunEkrani.kt -> ciz()) birebir taklit ederek
1080x1920 dikey magaza gorselleri uretir. Emulator olmadigi icin bu yontem
gercek oyun ekranina en yakin sonucu verir.

Kullanim: python3 araclar/ekran-goruntuleri.py
"""

import math
import os
import random

from PIL import Image, ImageDraw, ImageFilter, ImageFont

# ---------------------------------------------------------------------------
# Oyun sabitleri (OyunMotoru.kt ile ayni)
# ---------------------------------------------------------------------------
SANAL_GENISLIK = 1000.0
BASLANGIC_GENISLIK = 480.0
GORUNEN_SATIR = 16.0

SS = 2                      # supersample (anti-aliasing icin)
W, H = 1080, 1920

PROJE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CIKTI = os.path.join(PROJE, "magaza", "ekranlar")
os.makedirs(CIKTI, exist_ok=True)

FONT_B = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
FONT_R = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"

# ---------------------------------------------------------------------------
# Renkler (OyunEkrani.kt ile ayni)
# ---------------------------------------------------------------------------
GOKYUZU = ["#E8A857", "#C2703A", "#A85426", "#4A2208"]

# Bant 0 blok tonlari (kil tugu)
BLOK_PALET = [
    "#8B4513", "#A0522D", "#7A3B10", "#B87333", "#9E6028",
]

ALTIN_RENK = "#FFC542"
ALTIN_PARLAK = "#FFF3C4"
KOYU = "#0A0616"
MOR = "#E8B04B"
MOR_KOYU = "#2A1A05"


def hex2rgb(h):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def r_hex(kat):
    return BLOK_PALET[(kat % len(BLOK_PALET)) % len(BLOK_PALET)]


def font(boy, kalin=True):
    return ImageFont.truetype(FONT_B if kalin else FONT_R, boy)


def metin_ortala(d, metin, merkez_x, y, f, dolgu, golge=None, ofset=3):
    """Metni yatayda ortalar. golge verilirse arkasina koyu golge basar."""
    bbox = d.textbbox((0, 0), metin, font=f)
    x = merkez_x - (bbox[2] - bbox[0]) / 2 - bbox[0]
    if golge:
        d.text((x, y + ofset), metin, font=f, fill=golge)
    d.text((x, y), metin, font=f, fill=dolgu)
    return bbox[3] - bbox[1]


# ---------------------------------------------------------------------------
# Arka plan
# ---------------------------------------------------------------------------
def gokyuzu(Wt, Ht):
    img = Image.new("RGB", (Wt, Ht), hex2rgb(GOKYUZU[0]))
    d = ImageDraw.Draw(img)
    n = len(GOKYUZU) - 1
    bant = Ht / n
    for i in range(n):
        ust = hex2rgb(GOKYUZU[i])
        alt = hex2rgb(GOKYUZU[i + 1])
        y0 = int(i * bant)
        y1 = int((i + 1) * bant) + 2
        for y in range(y0, min(y1, Ht)):
            t = (y - y0) / max(1, (y1 - y0 - 1))
            c = tuple(int(ust[k] + (alt[k] - ust[k]) * t) for k in range(3))
            d.line([(0, y), (Wt, y)], fill=c)
    return img


def yildizlar(img, olcek, adet=110, col=True):
    """col=True ise toz zerreleri, degilse yildiz."""
    d = ImageDraw.Draw(img)
    r = random.Random(110)
    Wt, Ht = img.size
    if col:
        adet = 40
    for _ in range(adet):
        x = r.random() * Wt
        y = r.random() * Ht * 0.78
        yaricap = (0.6 + r.random() * 2.2) * olcek
        alfa = 0.12 + r.random() * 0.5
        if col:
            renk = (255, 230, 180) if alfa > 0.4 else (120, 80, 45)
        else:
            renk = tuple(int(255 * alfa * (1 - y / Ht * 0.4)) for _ in range(3))
        d.ellipse([x - yaricap, y - yaricap, x + yaricap, y + yaricap], fill=renk)
        # parlak yildizlara arti isini (sadece gece)
        if alfa > 0.5 and not col:
            uzun = yaricap * 3.2
            d.line([(x - uzun, y), (x + uzun, y)], fill=renk, width=max(1, int(olcek)))
            d.line([(x, y - uzun), (x, y + uzun)], fill=renk, width=max(1, int(olcek)))


# ---------------------------------------------------------------------------
# Blok cizimi
# ---------------------------------------------------------------------------
def yuvarlak(d, kutu, yaricap, dolgu=None, cizgi=None, kalinlik=1):
    try:
        d.rounded_rectangle(kutu, radius=yaricap, fill=dolgu,
                            outline=cizgi, width=kalinlik)
    except TypeError:
        d.rounded_rectangle(kutu, radius=yaricap, fill=dolgu)


def blok_ciz(img, sol, ust, gen, yuk, renk_h, altin, catlak, olcek, parlak_zaman=0.0):
    """Tek bir blogu cizer: govde + ust isik + alt golge + catlaklar."""
    if gen <= 1:
        return
    d = ImageDraw.Draw(img)
    renk = hex2rgb(ALTIN_RENK if altin else renk_h)
    yaricap = max(4 * olcek, min(yuk * 0.30, 17 * olcek))

    # altin parilti
    if altin:
        nabiz = 0.5 + 0.5 * math.sin(parlak_zaman)
        pay = (5 + nabiz * 6) * olcek
        parlak = Image.new("RGBA", img.size, (0, 0, 0, 0))
        dp = ImageDraw.Draw(parlak)
        yuvarlak(dp, [sol - pay, ust - pay, sol + gen + pay, ust + yuk + pay],
                 yaricap + pay,
                 dolgu=hex2rgb(ALTIN_PARLAK) + (int(52 + nabiz * 52),))
        parlak = parlak.filter(ImageFilter.GaussianBlur(7 * olcek))
        img.alpha_composite(parlak)

    # govde
    katman = Image.new("RGBA", img.size, (0, 0, 0, 0))
    dk = ImageDraw.Draw(katman)
    yuvarlak(dk, [sol, ust, sol + gen, ust + yuk], yaricap, dolgu=renk + (255,))

    # ust isik seridi
    ust_h = yuk * 0.30
    yuvarlak(dk, [sol + 3 * olcek, ust + 3 * olcek,
                  sol + gen - 3 * olcek, ust + 3 * olcek + ust_h],
             max(2, yuk * 0.12),
             dolgu=(255, 255, 255, int(255 * (0.42 if altin else 0.22))))

    # alt golge
    yuvarlak(dk, [sol, ust + yuk * 0.72, sol + gen, ust + yuk],
             max(2, yuk * 0.10), dolgu=hex2rgb(KOYU) + (52,))

    img.alpha_composite(katman)
    d = ImageDraw.Draw(img)

    # catlaklar
    if catlak > 0.02:
        kalin = max(1, int(yuk * 0.075 * olcek))
        a1 = int(255 * catlak * 0.75)
        noktalar = [
            (sol + gen * 0.30, ust + 2 * olcek),
            (sol + gen * 0.38, ust + yuk * 0.42),
            (sol + gen * 0.26, ust + yuk * 0.66),
            (sol + gen * 0.40, ust + yuk - 2 * olcek),
        ]
        d.line(noktalar, fill=(26, 10, 20, a1), width=kalin, joint="curve")
        if catlak > 0.45:
            a2 = int(255 * (catlak - 0.45) * 1.6)
            d.line([
                (sol + gen * 0.70, ust + 2 * olcek),
                (sol + gen * 0.62, ust + yuk * 0.55),
                (sol + gen * 0.74, ust + yuk - 2 * olcek),
            ], fill=(26, 10, 20, min(255, a2)), width=max(1, int(kalin * 0.8)),
                joint="curve")


# ---------------------------------------------------------------------------
# Sahne cizimi
# ---------------------------------------------------------------------------
class Sahne:
    """Bir oyun karesini cizer."""

    def __init__(self, dikey_sigma=1.0):
        self.olcek = SS
        self.W = W * SS
        self.H = H * SS
        self.bh = self.H / GORUNEN_SATIR
        self.tabanY = self.H * 0.94
        self.olcekX = self.W / SANAL_GENISLIK

    def yeni(self):
        img = gokyuzu(self.W, self.H).convert("RGBA")
        yildizlar(img, self.olcek)
        return img

    def kamera(self, adet):
        return max(0.0, (adet + 1) - 11.0)

    def kule(self, img, bloklar, kamera, lanet=0.0, lanet_aktif=False):
        alt_sinir = (kamera - 1.5)
        for i, b in enumerate(bloklar):
            if b["kat"] < alt_sinir:
                continue
            alt = self.tabanY - (b["kat"] - kamera) * self.bh
            ust = alt - self.bh
            if alt < -self.bh:
                continue
            if ust > self.H + self.bh:
                break

            catlak = 0.0
            if lanet_aktif and len(bloklar) > 0:
                katki = 1.25 - i / len(bloklar)
                catlak = max(0.0, min(1.0, lanet * katki))

            blok_ciz(img, b["x"] * self.olcekX, ust, b["genislik"] * self.olcekX,
                     self.bh, r_hex(b["kat"]), b["altin"], catlak,
                     self.olcek, parlak_zaman=2.0)

    def gezinen(self, img, bloklar, aktif, kamera):
        if not aktif or not bloklar:
            return
        ust_kat = len(bloklar)
        alt = self.tabanY - (ust_kat + 1 - kamera) * self.bh
        ust = alt - self.bh
        sol = aktif["x"] * self.olcekX
        gen = aktif["genislik"] * self.olcekX

        d = ImageDraw.Draw(img)
        hedef = bloklar[-1]
        for xx in (hedef["x"], hedef["x"] + hedef["genislik"]):
            x = xx * self.olcekX
            d.line([(x, ust - self.bh * 4), (x, ust)],
                   fill=(255, 255, 255, 33), width=max(1, int(2 * self.olcek)))

        blok_ciz(img, sol, ust, gen, self.bh, r_hex(ust_kat), aktif["altin"],
                 0.0, self.olcek, parlak_zaman=0.0)

    def efekt_mukemmel(self, img, x_sanal, gen_sanal, kat, kamera, ilerleme=0.35):
        alt = self.tabanY - (kat - kamera) * self.bh
        merkez_x = x_sanal * self.olcekX
        yari = (gen_sanal * self.olcekX) / 2 * (1 + ilerleme * 0.55)
        yuk = self.bh * (1 + ilerleme * 0.5)
        d = ImageDraw.Draw(img)
        kutu = [merkez_x - yari, alt - yuk, merkez_x + yari, alt]
        yuvarlak(d, kutu, 10 * self.olcek,
                 cizgi=(255, 255, 255, int(255 * (1 - ilerleme) * 0.9)),
                 kalinlik=max(1, int(4 * self.olcek * (1 - ilerleme))))

    def lanet_cubugu(self, img, lanet):
        d = ImageDraw.Draw(img)
        gen = self.W * 0.66
        x = (self.W - gen) / 2
        y = self.H - 38 * self.olcek * 2.6
        yuk = 7 * self.olcek * 2.0
        yuvarlak(d, [x, y, x + gen, y + yuk], yuk / 2,
                 dolgu=(255, 255, 255, 31))
        dolu = max(yuk, gen * lanet)
        renk = hex2rgb("#FF3B30" if lanet > 0.65 else "#FF8A4C")
        yuvarlak(d, [x, y, x + dolu, y + yuk], yuk / 2, dolgu=renk + (255,))

    def lanet_vinyet(self, img, lanet):
        if lanet <= 0.01:
            return
        v = Image.new("RGBA", img.size, (0, 0, 0, 0))
        dv = ImageDraw.Draw(v)
        merkez = (self.W / 2, self.H * 0.72)
        yaricap = self.H * 0.85
        # halkalar halinde radial kirmizi
        adim = 14
        for i in range(adim, 0, -1):
            t = i / adim
            rr = yaricap * t
            alfa = int(255 * 0.40 * lanet * (t ** 2.2))
            dv.ellipse([merkez[0] - rr, merkez[1] - rr,
                        merkez[0] + rr, merkez[1] + rr],
                       outline=(255, 59, 48, alfa), width=int(rr * 0.35) + 6)
        v = v.filter(ImageFilter.GaussianBlur(60 * self.olcek))
        img.alpha_composite(v)

    def bitir(self, img):
        return img.convert("RGB").resize((W, H), Image.LANCZOS)


# ---------------------------------------------------------------------------
# Blok yigini uretici
# ---------------------------------------------------------------------------
def yigin(adet, altin_indeksler=(), isabet=0.30):
    """
    Gercege yakin bir kule uretir. isabet = mukemmel vurus orani.
    Donus: blok listesi (x, genislik, kat, altin)
    """
    r = random.Random(7)
    bloklar = []
    gen = BASLANGIC_GENISLIK
    x = (SANAL_GENISLIK - gen) / 2
    bloklar.append({"x": x, "genislik": gen, "kat": 0, "altin": False})

    for kat in range(1, adet):
        ust = bloklar[-1]
        hata = r.gauss(0, 26) if r.random() > isabet else r.gauss(0, 4)
        yeni_x = ust["x"] + hata
        sol = max(yeni_x, ust["x"])
        sag = min(yeni_x + ust["genislik"], ust["x"] + ust["genislik"])
        gen = max(70.0, sag - sol)
        x = max(0.0, min(sol, SANAL_GENISLIK - gen))
        bloklar.append({
            "x": x, "genislik": gen, "kat": kat,
            "altin": kat in altin_indeksler,
        })
    return bloklar


# ---------------------------------------------------------------------------
# Ortak HUD
# ---------------------------------------------------------------------------
def hud_skor(d, skor, kat, olcek, y_bas=0):
    f_skor = font(int(52 * olcek * SS / 2))
    f_kat = font(int(14 * olcek * SS / 2))
    d_merkez = W * SS / 2

    metin_ortala(d, str(skor), d_merkez, y_bas + int(70 * SS) + 18,
                 font(int(56 * SS)), (255, 255, 255, 255),
                 golge=(10, 6, 22, 220), ofset=3 * SS)
    metin_ortala(d, f"{kat}. KAT", d_merkez,
                 y_bas + int(70 * SS) + 18 + int(64 * SS),
                 font(int(15 * SS)), (255, 255, 255, 140),
                 golge=(10, 6, 22, 160), ofset=2 * SS)


def rozet(d, metin, merkez_x, y, olcek, dolgu, yazi_renk, boy=15):
    f = font(int(boy * SS))
    bbox = d.textbbox((0, 0), metin, font=f)
    gw = bbox[2] - bbox[0]
    gh = bbox[3] - bbox[1]
    px, py = int(22 * SS), int(11 * SS)
    kutu = [merkez_x - gw / 2 - px, y, merkez_x + gw / 2 + px, y + gh + py * 2]
    yuvarlak(d, kutu, int((gh + py * 2) / 2), dolgu=dolgu)
    d.text((merkez_x - gw / 2 - bbox[0], y + py - bbox[1]), metin, font=f,
           fill=yazi_renk)


def alt_kaptan(d, metin, olcek, ust_metin=None):
    """Ekranin altina, okunur bir baslik seridi ekler (magaza gorseli icin)."""
    f = font(int(40 * SS))
    f2 = font(int(20 * SS), kalin=False)
    bbox = d.textbbox((0, 0), metin, font=f)
    y = H * SS - int(230 * SS)
    if ust_metin:
        metin_ortala(d, ust_metin, W * SS / 2, y - int(46 * SS), f2,
                     (255, 255, 255, 190), golge=(8, 4, 18, 230), ofset=2 * SS)
    metin_ortala(d, metin, W * SS / 2, y, f, (255, 255, 255, 255),
                 golge=(8, 4, 18, 240), ofset=3 * SS)


# ---------------------------------------------------------------------------
# Ekranlar
# ---------------------------------------------------------------------------
def ekran_menu():
    s = Sahne()
    img = s.yeni()
    d = ImageDraw.Draw(img)
    o = SS
    mx = W * SS / 2

    # ziggurat silueti (alt kisimda)
    zig = Image.new("RGBA", img.size, (0, 0, 0, 0))
    dz = ImageDraw.Draw(zig)
    taban = int(img.size[1] * 0.995)
    kat_y = int(img.size[1] * 0.042)
    for i, oran in enumerate([0.62, 0.53, 0.44, 0.35, 0.26]):
        gen = int(img.size[0] * oran)
        sol = (img.size[0] - gen) // 2
        alt = taban - i * kat_y
        ust = alt - kat_y
        ton = (138, 74, 10, int(105 - i * 12))
        dz.rounded_rectangle([sol, ust, sol + gen, alt], radius=int(kat_y * 0.2), fill=ton)
        dz.rectangle([sol, ust, sol + gen, ust + int(kat_y * 0.26)], fill=(240, 192, 112, int(75 - i * 9)))
        dz.rectangle([sol, ust + int(kat_y * 0.62), sol + gen, ust + int(kat_y * 0.76)], fill=(74, 34, 8, int(55)))
    img.alpha_composite(zig)

    # vitrin kulesi: belirgin ama yazilari bastirmayacak kadar soluk
    kule = yigin(7, isabet=0.6)
    vitrin = Image.new("RGBA", img.size, (0, 0, 0, 0))
    s.kule(vitrin, kule, s.kamera(len(kule)))
    vitrin.putalpha(vitrin.getchannel("A").point(lambda a: int(a * 0.42)))
    img.alpha_composite(vitrin)

    # karartma
    perde = Image.new("RGBA", img.size, (0, 0, 0, 0))
    dp = ImageDraw.Draw(perde)
    for yy in range(img.size[1]):
        t = yy / img.size[1]
        alfa = int(70 * (1 - abs(t - 0.45) * 1.2))
        alfa = max(0, min(90, alfa))
        dp.line([(0, yy), (img.size[0], yy)], fill=(74, 34, 8, alfa))
    img.alpha_composite(perde)
    d = ImageDraw.Draw(img)

    y = int(430 * o)
    # baslik
    f_bas = font(int(92 * SS))
    d.text((mx - (d.textbbox((0, 0), "BABİL", font=f_bas)[2]) / 2, y),
           "BABİL", font=f_bas, fill=hex2rgb(ALTIN_RENK) + (140,))
    metin_ortala(d, "BABİL", mx, y, f_bas, (255, 255, 255, 255),
                 golge=(60, 24, 90, 255), ofset=6 * SS)

    metin_ortala(d, "Kule çökmeden ne kadar yükseğe?",
                 mx, y + int(122 * o), font(int(23 * SS)),
                 (255, 255, 255, 168), golge=(10, 6, 22, 200), ofset=2 * SS)

    # basla butonu
    by = y + int(228 * o)
    bw = W * SS * 0.62
    bh_ = int(64 * o)
    kutu = [mx - bw / 2, by, mx + bw / 2, by + bh_]
    # parlama
    parlak = Image.new("RGBA", img.size, (0, 0, 0, 0))
    dp2 = ImageDraw.Draw(parlak)
    yuvarlak(dp2, [kutu[0] - 14 * o, kutu[1] - 14 * o,
                   kutu[2] + 14 * o, kutu[3] + 14 * o],
             int(24 * o), dolgu=hex2rgb(MOR) + (110,))
    parlak = parlak.filter(ImageFilter.GaussianBlur(22 * o))
    img.alpha_composite(parlak)
    d = ImageDraw.Draw(img)
    yuvarlak(d, kutu, int(19 * o), dolgu=hex2rgb(MOR) + (255,))
    metin_ortala(d, "BAŞLA", mx, by + int(17 * o), font(int(28 * SS)),
                 hex2rgb(MOR_KOYU) + (255,))

    # rekor satirlari
    sy = by + int(118 * o)
    for etiket, deger in (("En iyi skor", "1.284"), ("En yüksek kule", "34 kat")):
        f_e = font(int(19 * SS), kalin=False)
        f_d = font(int(19 * SS))
        sol_x = mx - bw / 2 + int(4 * o)
        sag_x = mx + bw / 2 - int(4 * o)
        b = d.textbbox((0, 0), deger, font=f_d)
        d.text((sol_x, sy), etiket, font=f_e, fill=(255, 255, 255, 120))
        d.text((sag_x - (b[2] - b[0]), sy), deger, font=f_d,
               fill=(255, 255, 255, 225))
        sy += int(32 * o)

    alt_kaptan(d, "Tek dokunuşla kule yüksel", o, "TEK PARMAK · ÇEVRİMDIŞI")
    return s.bitir(img)


def ekran_oyun():
    s = Sahne()
    img = s.yeni()
    kule = yigin(13, isabet=0.42)
    kam = s.kamera(len(kule))
    s.kule(img, kule, kam)

    aktif = {"x": 120.0, "genislik": kule[-1]["genislik"], "altin": False}
    s.gezinen(img, kule, aktif, kam)
    s.efekt_mukemmel(img, kule[-2]["x"] + kule[-2]["genislik"] / 2,
                     kule[-2]["genislik"], len(kule) - 2, kam, 0.30)

    d = ImageDraw.Draw(img)
    hud_skor(d, 340, len(kule), SS / 2.0)
    rozet(d, "KOMBO x5", W * SS / 2, int(H * SS * 0.30), SS,
          hex2rgb(ALTIN_PARLAK) + (28,), hex2rgb(ALTIN_PARLAK) + (255,), boy=21)

    alt_kaptan(d, "Tam üstüne oturt, genişliği koru", SS / 2,
               "MÜKEMMEL VURUŞ = KOMBO")
    return s.bitir(img)


def ekran_altin():
    s = Sahne()
    img = s.yeni()
    kule = yigin(10, altin_indeksler=(9,), isabet=0.5)
    kam = s.kamera(len(kule))
    s.kule(img, kule, kam)

    aktif = {"x": 300.0, "genislik": kule[-1]["genislik"], "altin": True}
    s.gezinen(img, kule, aktif, kam)

    d = ImageDraw.Draw(img)
    hud_skor(d, 186, len(kule), SS / 2.0)
    rozet(d, "ALTIN BLOK!", W * SS / 2, int(H * SS * 0.315), SS,
          hex2rgb(ALTIN_RENK) + (38,), hex2rgb(ALTIN_PARLAK) + (255,), boy=19)

    alt_kaptan(d, "Altın bloğu yakala, kuleyi geri kazan", SS / 2,
               "BLOĞUN GENİŞLİĞİ ARTSIN")
    return s.bitir(img)


def ekran_lanet():
    s = Sahne()
    img = s.yeni()
    kule = yigin(31, isabet=0.5)
    kam = s.kamera(len(kule))
    s.lanet_vinyet(img, 0.72)
    s.kule(img, kule, kam, lanet=0.72, lanet_aktif=True)

    aktif = {"x": 40.0, "genislik": kule[-1]["genislik"], "altin": False}
    s.gezinen(img, kule, aktif, kam)
    s.lanet_cubugu(img, 0.72)

    d = ImageDraw.Draw(img)
    hud_skor(d, 892, len(kule), SS / 2.0)
    rozet(d, "BABİL'İN LANETİ", W * SS / 2, int(H * SS * 0.30), SS,
          (255, 59, 48, 42), (255, 130, 130, 255), boy=17)

    alt_kaptan(d, "Kule çökmeden yükselmeye devam et", SS / 2,
               "25. KATTAN SONRA LANET BAŞLAR")
    return s.bitir(img)


def ekran_son():
    s = Sahne()
    img = s.yeni()
    kule = yigin(29, isabet=0.45)
    kam = s.kamera(len(kule))
    s.lanet_vinyet(img, 0.85)
    s.kule(img, kule, kam, lanet=0.85, lanet_aktif=True)
    s.lanet_cubugu(img, 1.0)

    # karartma
    perde = Image.new("RGBA", img.size, (10, 6, 22, 205))
    img.alpha_composite(perde)
    d = ImageDraw.Draw(img)
    o = SS
    mx = W * SS / 2

    kw = W * SS * 0.84
    kh = int(560 * o)
    ky = (H * SS - kh) / 2
    kutu = [mx - kw / 2, ky, mx + kw / 2, ky + kh]

    # kart
    kart = Image.new("RGBA", img.size, (0, 0, 0, 0))
    dk2 = ImageDraw.Draw(kart)
    yuvarlak(dk2, kutu, int(30 * o), dolgu=(27, 16, 51, 252))
    yuvarlak(dk2, kutu, int(30 * o), cizgi=(142, 124, 255, 70),
             kalinlik=int(2 * o))
    img.alpha_composite(kart)
    d = ImageDraw.Draw(img)

    y = ky + int(42 * o)
    metin_ortala(d, "Kule çöktü", mx, y, font(int(38 * SS)),
                 hex2rgb("#FF9C8C") + (255,))

    y += int(76 * o)
    metin_ortala(d, "892", mx, y, font(int(84 * SS)), (255, 255, 255, 255),
                 golge=(0, 0, 0, 160), ofset=3 * SS)
    metin_ortala(d, "29 kat", mx, y + int(96 * o), font(int(22 * SS)),
                 (255, 255, 255, 128))

    y += int(150 * o)
    rozet(d, "YENİ REKOR!", mx, y, o, (255, 197, 66, 34),
          hex2rgb(ALTIN_PARLAK) + (255,), boy=17)

    y += int(74 * o)
    by1 = y
    yuvarlak(d, [mx - kw / 2 + int(44 * o), by1,
                 mx + kw / 2 - int(44 * o), by1 + int(60 * o)],
             int(18 * o), dolgu=hex2rgb(MOR) + (255,))
    metin_ortala(d, "TEKRAR OYNA", mx, by1 + int(15 * o),
                 font(int(25 * SS)), hex2rgb(MOR_KOYU) + (255,))

    by2 = by1 + int(72 * o)
    yuvarlak(d, [mx - kw / 2 + int(44 * o), by2,
                 mx + kw / 2 - int(44 * o), by2 + int(56 * o)],
             int(18 * o), cizgi=(255, 255, 255, 90), kalinlik=int(2 * o))
    metin_ortala(d, "MENÜ", mx, by2 + int(14 * o), font(int(22 * SS)),
                 (255, 255, 255, 200))

    alt_kaptan(d, "Rekorunu kır", o, "HER OYUN YENİ BİR DENEME")
    return s.bitir(img)


# ---------------------------------------------------------------------------
def main():
    ureticiler = [
        ("01-menu.png", ekran_menu),
        ("02-oyun.png", ekran_oyun),
        ("03-altin-blok.png", ekran_altin),
        ("04-lanet.png", ekran_lanet),
        ("05-rekor.png", ekran_son),
    ]
    print("▶ Ekran goruntuleri uretiliyor...")
    for ad, fn in ureticiler:
        yol = os.path.join(CIKTI, ad)
        fn().save(yol, "PNG", optimize=True)
        print(f"   {ad}")
    print(f"✅ {len(ureticiler)} goruntu hazir: {CIKTI}")


if __name__ == "__main__":
    main()
