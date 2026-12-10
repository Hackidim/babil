#!/usr/bin/env python3
"""
Babil — ses efektlerini sifirdan sentezler.

Harici kutuphane yok; sadece Python'un dalga (wave) modulu kullanilir.
Uretilen WAV'lar app/src/main/res/raw/ altina yazilir ve SoundPool ile
calinir. Boylece APK'ya hazir ses dosyasi bagimliligi olmaz.

Kullanim: python3 araclar/ses-uret.py
"""

import math
import os
import random
import struct
import wave

ORNEKLEME = 44100
PROJE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
HEDEF = os.path.join(PROJE, "app", "src", "main", "res", "raw")


# ---------------------------------------------------------------------------
# Yardimcilar
# ---------------------------------------------------------------------------
def wav_yaz(ad, ornekler):
    """[-1, 1] araligindaki float listesini 16-bit mono WAV olarak yazar."""
    os.makedirs(HEDEF, exist_ok=True)
    yol = os.path.join(HEDEF, ad)
    with wave.open(yol, "wb") as f:
        f.setnchannels(1)
        f.setsampwidth(2)
        f.setframerate(ORNEKLEME)
        cerceveler = bytearray()
        for s in ornekler:
            v = int(max(-1.0, min(1.0, s)) * 32000)
            cerceveler += struct.pack("<h", v)
        f.writeframes(bytes(cerceveler))
    boyut = os.path.getsize(yol)
    print(f"   {ad} ({boyut // 1024} KB, {len(ornekler) / ORNEKLEME:.2f} sn)")


def zarf(i, n, atak=0.01, sonum=2.6):
    """Hizli atak, ustel sonum. i: ornek indeksi, n: toplam ornek."""
    t = i / ORNEKLEME
    sure = n / ORNEKLEME
    a = min(1.0, t / atak) if atak > 0 else 1.0
    kalan = max(0.0, 1.0 - t / sure)
    return a * (kalan ** sonum)


def bos(n, doldur=0.0):
    return [doldur] * n


def ekle(hedef, kaynak, ofset=0, kazanc=1.0):
    for i, s in enumerate(kaynak):
        j = ofset + i
        if 0 <= j < len(hedef):
            hedef[j] += s * kazanc


def sin(f, t, faz=0.0):
    return math.sin(2.0 * math.pi * f * t + faz)


def testere(f, t):
    x = (f * t) % 1.0
    return 2.0 * x - 1.0


def ucgen(f, t):
    x = (f * t) % 1.0
    return 4.0 * abs(x - 0.5) - 1.0


def gurultu(rnd):
    return rnd.uniform(-1.0, 1.0)


def alcak_gecir(sinyal, katsayi):
    """Basit tek kutuplu alcak geciren."""
    cikti = []
    onceki = 0.0
    for s in sinyal:
        onceki = onceki + katsayi * (s - onceki)
        cikti.append(onceki)
    return cikti


def yuksek_gecir(sinyal, katsayi):
    """Basit tek kutuplu yuksek geciren."""
    cikti = []
    onceki_giris = 0.0
    onceki_cikis = 0.0
    for s in sinyal:
        onceki_cikis = katsayi * (onceki_cikis + s - onceki_giris)
        onceki_giris = s
        cikti.append(onceki_cikis)
    return cikti


def normalize(sinyal, tepe=0.9):
    m = max((abs(s) for s in sinyal), default=0.0)
    if m <= 0.0001:
        return sinyal
    k = tepe / m
    return [s * k for s in sinyal]


# ---------------------------------------------------------------------------
# Sesler
# ---------------------------------------------------------------------------
def ses_vurus():
    """Blogun oturma sesi: yumusak ahsap/tas vurusu."""
    n = int(ORNEKLEME * 0.18)
    rnd = random.Random(1)
    out = bos(n)

    # govde: alcak frekansli 'tok' vurus
    for i in range(n):
        t = i / ORNEKLEME
        e = zarf(i, n, atak=0.002, sonum=4.2)
        f = 210.0 * (1.0 - t * 1.6)
        out[i] += sin(max(60.0, f), t) * e * 0.75
        out[i] += sin(max(90.0, f * 2.1), t) * e * 0.25

    # kisa gurultu patlamasi (temas hissi)
    g = [gurultu(rnd) for _ in range(int(ORNEKLEME * 0.035))]
    g = alcak_gecir(g, 0.55)
    dolu = [s * zarf(i, len(g), 0.0005, 3.0) for i, s in enumerate(g)]
    ekle(out, dolu, 0, 0.32)

    return normalize(out, 0.72)


def ses_mukemmel():
    """Mukemmel vurus: parlak, kisa, odullendirici."""
    n = int(ORNEKLEME * 0.42)
    out = bos(n)

    # iki notali parlak arpej (yukari)
    notalar = [(784.0, 0.000), (1175.0, 0.075), (1568.0, 0.145)]
    for frek, gecikme in notalar:
        ofset = int(gecikme * ORNEKLEME)
        uzunluk = n - ofset
        if uzunluk <= 0:
            continue
        parca = bos(uzunluk)
        for i in range(uzunluk):
            t = i / ORNEKLEME
            e = zarf(i, uzunluk, atak=0.003, sonum=3.4)
            # ustel azalan frekansli celik benzeri ton
            parca[i] += sin(frek, t) * 0.55
            parca[i] += sin(frek * 2.0, t) * 0.22
            parca[i] += sin(frek * 3.01, t) * 0.10
        ekle(out, parca, ofset, 0.5)

    return normalize(out, 0.68)


def ses_altin():
    """Altin blok: isiltili, metalik, artan."""
    n = int(ORNEKLEME * 0.62)
    out = bos(n)

    # hizli yukari arpej (major triad ust oktav)
    for k, (frek, gecikme) in enumerate([
        (1046.5, 0.000), (1318.5, 0.055), (1568.0, 0.110),
        (2093.0, 0.165), (2637.0, 0.225),
    ]):
        ofset = int(gecikme * ORNEKLEME)
        uzunluk = n - ofset
        if uzunluk <= 0:
            continue
        parca = bos(uzunluk)
        for i in range(uzunluk):
            t = i / ORNEKLEME
            e = zarf(i, uzunluk, atak=0.002, sonum=3.8)
            parca[i] += sin(frek, t) * 0.5
            parca[i] += sin(frek * 2.0, t) * 0.25
            parca[i] += sin(frek * 4.02, t) * 0.12
            # hafif tremolo: isilti hissi
            parca[i] *= 1.0 + 0.16 * math.sin(2 * math.pi * 22.0 * t)
        ekle(out, parca, ofset, 0.42)

    return normalize(out, 0.70)


def ses_cokus():
    """Kule coktu: derin gumburtu + uzun kuyruk."""
    n = int(ORNEKLEME * 1.35)
    rnd = random.Random(7)
    out = bos(n)

    # derin gumburtu
    for i in range(n):
        t = i / ORNEKLEME
        e = zarf(i, n, atak=0.004, sonum=2.2)
        f = 120.0 * math.exp(-t * 2.6) + 34.0
        out[i] += sin(f, t) * e * 0.85
        out[i] += sin(f * 1.5, t) * e * 0.28

    # gurultu kuyrugu (moloz)
    g = [gurultu(rnd) for _ in range(int(ORNEKLEME * 0.85))]
    g = alcak_gecir(g, 0.10)
    dolu = [s * zarf(i, len(g), 0.004, 2.6) for i, s in enumerate(g)]
    ekle(out, dolu, int(0.02 * ORNEKLEME), 0.55)

    # ustune kisa bir "crack"
    c = [gurultu(rnd) for _ in range(int(ORNEKLEME * 0.09))]
    c = yuksek_gecir(c, 0.72)
    dolu2 = [s * zarf(i, len(c), 0.0005, 2.0) for i, s in enumerate(c)]
    ekle(out, dolu2, 0, 0.34)

    return normalize(out, 0.82)


def ses_basla():
    """Oyun baslangici: yumusak yukselen cingirak."""
    n = int(ORNEKLEME * 0.55)
    out = bos(n)

    for frek, gecikme, kazanc in [(523.25, 0.0, 0.5), (784.0, 0.10, 0.42),
                                  (1046.5, 0.20, 0.35)]:
        ofset = int(gecikme * ORNEKLEME)
        uzunluk = n - ofset
        if uzunluk <= 0:
            continue
        parca = bos(uzunluk)
        for i in range(uzunluk):
            t = i / ORNEKLEME
            e = zarf(i, uzunluk, atak=0.014, sonum=2.8)
            parca[i] += sin(frek, t) * 0.6 + ucgen(frek * 2.0, t) * 0.12
        ekle(out, parca, ofset, kazanc)

    return normalize(out, 0.55)


def ses_buton():
    """Kisa arayuz tiklamasi."""
    n = int(ORNEKLEME * 0.09)
    out = bos(n)
    for i in range(n):
        t = i / ORNEKLEME
        e = zarf(i, n, atak=0.001, sonum=4.5)
        f = 900.0 * (1.0 - t * 3.0) + 320.0
        out[i] += sin(f, t) * e * 0.8
        out[i] += sin(f * 2.0, t) * e * 0.2
    return normalize(out, 0.48)


def ses_kombo():
    """Kombo arttikca calinan kisa parlak ping."""
    n = int(ORNEKLEME * 0.26)
    out = bos(n)
    for i in range(n):
        t = i / ORNEKLEME
        e = zarf(i, n, atak=0.001, sonum=3.6)
        out[i] += sin(1760.0, t) * e * 0.6
        out[i] += sin(2640.0, t) * e * 0.28
        out[i] += sin(3520.0, t) * e * 0.12
    return normalize(out, 0.50)


def main():
    print("▶ Ses efektleri sentezleniyor...")
    sesler = [
        ("sfx_vurus.wav", ses_vurus),
        ("sfx_mukemmel.wav", ses_mukemmel),
        ("sfx_altin.wav", ses_altin),
        ("sfx_cokus.wav", ses_cokus),
        ("sfx_basla.wav", ses_basla),
        ("sfx_buton.wav", ses_buton),
        ("sfx_kombo.wav", ses_kombo),
    ]
    for ad, uret in sesler:
        wav_yaz(ad, uret())
    print(f"✅ Hazir: {HEDEF}")


if __name__ == "__main__":
    main()
