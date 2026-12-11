#!/usr/bin/env python3
"""
Babil — dongu muzigi.

30 saniyelik, mono, 22050 Hz. Dusuk drone + ara sira yumusak arpej.
Dongu basi ve sonu eslesir (ilk/son 0.5 sn fade) ki kesintisiz tekrar etsin.

Kullanim: python3 araclar/muzik-uret.py
"""

import math
import os
import struct
import wave

import numpy as np

SR = 22050          # muzik icin 22050 yeterli, dosya yari yariya kucuk
SURE = 30.0
PROJE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
HEDEF = os.path.join(PROJE, "app", "src", "main", "res", "raw")

# A minor pentatonik (koyu, antik hava)
PENTATONIK = [220.00, 261.63, 293.66, 329.63, 392.00, 440.00]


def sin(f, t, faz=0.0):
    return np.sin(2.0 * np.pi * f * t + faz)


def yumusak_baslangic(sinyal, sn=0.5):
    """Dongunun basi ve sonunu esitler."""
    n = len(sinyal)
    k = int(SR * sn)
    if k * 2 >= n:
        return sinyal
    zarf = np.ones(n)
    zarf[:k] = np.linspace(0.0, 1.0, k)
    zarf[-k:] = np.linspace(1.0, 0.0, k)
    return sinyal * zarf


def drone(n):
    """
    Altta surekli bir drone: kok notasi + besli + hafif detune.

    Detune (0.3 Hz fark) yavas bir vuru (beating) yaratir — canli his.
    """
    t = np.arange(n) / SR
    x = np.zeros(n)
    # A2 kok
    x += sin(110.0, t) * 0.26
    x += sin(110.3, t) * 0.20          # detune
    # E3 besli
    x += sin(164.81, t) * 0.13
    # A3 oktav, cok hafif
    x += sin(220.0, t) * 0.06
    # Yavas nefes: 8 saniyelik sisme
    x *= 0.78 + 0.22 * np.sin(2 * np.pi * t / 8.0)
    return x


def arpej_efekti(n, baslangic, sure_nota=0.9, kazanc=0.16):
    """Tek bir yumusak arpej notasi (ucgen + sin karisimi)."""
    bas = int(baslangic * SR)
    uzunluk = int(sure_nota * SR)
    if bas + uzunluk >= n:
        uzunluk = max(0, n - bas - 1)
    if uzunluk <= 0:
        return np.zeros(n)
    t = np.arange(uzunluk) / SR
    ton = (
        sin(PENTATONIK[0] * 0, t) * 0
    )
    return ton


def arpej_notasi(frek, n, baslangic, sure_nota=1.1, kazanc=0.15):
    bas = int(baslangic * SR)
    uzunluk = int(sure_nota * SR)
    if bas >= n or uzunluk <= 0:
        return np.zeros(n)
    uzunluk = min(uzunluk, n - bas)
    t = np.arange(uzunluk) / SR

    # zarf: yumusak atak, ustel sonum
    atak = int(SR * 0.12)
    zarf = np.ones(uzunluk)
    if atak > 1:
        zarf[:atak] = np.linspace(0.0, 1.0, atak)
    zarf *= np.exp(-t * 2.4)

    ton = (
        sin(frek, t) * 0.62
        + sin(frek * 2.0, t) * 0.22
        + sin(frek * 3.01, t) * 0.08
    )
    # cok hafif titresim — canli his
    ton *= 1.0 + 0.06 * np.sin(2 * np.pi * 5.5 * t)

    out = np.zeros(n)
    out[bas:bas + uzunluk] = ton * zarf * kazanc
    return out


def uret():
    n = int(SR * SURE)
    mix = drone(n)

    # Arpejler: 8 saniyede bir, pentatonikten sirayla
    zamanlar = [2.0, 9.5, 17.0, 24.5]
    for i, z in enumerate(zamanlar):
        frek = PENTATONIK[(i * 2) % len(PENTATONIK)] * 2.0
        mix += arpej_notasi(frek, n, z, sure_nota=1.4, kazanc=0.135)
        # ikinci, daha pes bir not (bir adim sonra)
        frek2 = PENTATONIK[(i * 2 + 1) % len(PENTATONIK)] * 2.0
        mix += arpej_notasi(frek2, n, z + 0.62, sure_nota=1.2, kazanc=0.10)

    # Cok hafif alcak frekansli gurultu (ruzgar hissi)
    rnd = np.random.default_rng(7)
    ruzgar = rnd.uniform(-1.0, 1.0, n)
    # basit alcak geciren
    acc = 0.0
    for i in range(n):
        acc += 0.004 * (ruzgar[i] - acc)
        ruzgar[i] = acc
    mix += ruzgar * 0.55

    mix = yumusak_baslangic(mix, 0.5)

    tepe = float(np.max(np.abs(mix))) or 1.0
    mix = mix / tepe * 0.72

    return mix


def yaz(sinyal, ad="muzik_dongu.wav"):
    os.makedirs(HEDEF, exist_ok=True)
    yol = os.path.join(HEDEF, ad)
    with wave.open(yol, "wb") as f:
        f.setnchannels(1)
        f.setsampwidth(2)
        f.setframerate(SR)
        f.writeframes((np.clip(sinyal, -1, 1) * 30000).astype("<i2").tobytes())
    boyut = os.path.getsize(yol)
    print(f"   {ad} ({boyut // 1024} KB, {len(sinyal)/SR:.1f} sn)")
    return yol


def main():
    print("▶ Dongu muzigi uretiliyor...")
    yaz(uret())
    print(f"✅ Hazir: {HEDEF}")


if __name__ == "__main__":
    main()
