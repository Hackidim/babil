#!/usr/bin/env python3
"""
Babil — prosedurel ses motoru (sfxr/zfxr esinli).

Harici kutuphane yok; numpy + wave. Sfxr'in klasik dalga bicimlerini
(kare, testere, ucgen, gurultu, darbe) ve zarf/frekans kaydirma
parametrelerini uygular. Boylece her efekt "canli" ve retro duyar.

Kullanim: python3 araclar/ses-motoru.py
"""

import math
import os
import struct
import wave

import numpy as np

SR = 44100
PROJE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
HEDEF = os.path.join(PROJE, "app", "src", "main", "res", "raw")


# ---------------------------------------------------------------------------
# Dalga bicimleri (sfxr ailesi)
# ---------------------------------------------------------------------------
def dalga_kare(faz):
    return np.where((faz % 1.0) < 0.5, 1.0, -1.0)


def dalga_testere(faz):
    return 2.0 * (faz % 1.0) - 1.0


def dalga_ucgen(faz):
    return 4.0 * np.abs((faz % 1.0) - 0.5) - 1.0


def dalga_sin(faz):
    return np.sin(2.0 * np.pi * faz)


def dalga_darbe(faz, gorev=0.5):
    return np.where((faz % 1.0) < gorev, 1.0, -1.0)


def dalga_gurultu(n, rnd):
    return rnd.uniform(-1.0, 1.0, n)


# ---------------------------------------------------------------------------
# Cekirdek: sfxr tarzi tek ses uretimi
# ---------------------------------------------------------------------------
def sfxr(
    sure,
    dalga="kare",
    f_bas=440.0,
    f_son=None,
    frekans_egrisi="dogrusal",
    gorev=0.5,
    ses=0.7,
    atak=0.005,
    sonum_gucu=3.0,
    titresim_hz=0.0,
    titresim_derinlik=0.0,
    gurultu_karisim=0.0,
    alcak_gecir=0.0,
    yuksek_gecir=0.0,
    faz_kaymasi=0.0,
    tohum=None,
):
    """Tek bir prosedurel efekt uretir, [-1,1] numpy dizisi doner."""
    n = int(SR * sure)
    t = np.arange(n) / SR
    rnd = np.random.default_rng(tohum)

    # --- frekans egrisi
    if f_son is None:
        f_son = f_bas
    ilerleme = np.linspace(0.0, 1.0, n)
    if frekans_egrisi == "ustel":
        frek = f_bas * (f_son / max(f_bas, 1e-6)) ** ilerleme
    elif frekans_egrisi == "log":
        frek = np.exp(np.log(max(f_bas, 1e-6)) * (1 - ilerleme) + np.log(max(f_son, 1e-6)) * ilerleme)
    else:
        frek = f_bas + (f_son - f_bas) * ilerleme

    # --- titresim
    if titresim_hz > 0 and titresim_derinlik > 0:
        frek = frek * (1.0 + titresim_derinlik * np.sin(2 * np.pi * titresim_hz * t))

    # --- faz birikimi (frekans degisse de dogru)
    faz = faz_kaymasi + np.cumsum(frek) / SR

    # --- dalga
    if dalga == "kare":
        x = dalga_kare(faz)
    elif dalga == "testere":
        x = dalga_testere(faz)
    elif dalga == "ucgen":
        x = dalga_ucgen(faz)
    elif dalga == "darbe":
        x = dalga_darbe(faz, gorev)
    elif dalga == "sin":
        x = dalga_sin(faz)
    elif dalga == "gurultu":
        x = dalga_gurultu(n, rnd)
    else:
        x = dalga_sin(faz)

    # --- gurultu karisimi
    if gurultu_karisim > 0:
        x = x * (1 - gurultu_karisim) + dalga_gurultu(n, rnd) * gurultu_karisim

    # --- zarf: hizli atak + ustel sonum
    zarf = np.ones(n)
    if atak > 0:
        a = int(SR * atak)
        if a > 1:
            zarf[:a] = np.linspace(0.0, 1.0, a)
    kalan = np.linspace(1.0, 0.0, n) ** sonum_gucu
    x = x * zarf * kalan

    # --- filtreler
    if alcak_gecir > 0:
        k = max(0.001, min(0.999, alcak_gecir))
        y = np.empty_like(x)
        acc = 0.0
        for i in range(n):
            acc += k * (x[i] - acc)
            y[i] = acc
        x = y
    if yuksek_gecir > 0:
        k = max(0.001, min(0.999, yuksek_gecir))
        y = np.empty_like(x)
        onceki_x = 0.0
        onceki_y = 0.0
        for i in range(n):
            onceki_y = k * (onceki_y + x[i] - onceki_x)
            onceki_x = x[i]
            y[i] = onceki_y
        x = y

    tepe = float(np.max(np.abs(x))) or 1.0
    return (x / tepe) * ses


def karistir(*kanallar):
    """Ayni uzunlukta olmayan dizileri en uzuna gore toplar."""
    n = max(len(k) for k in kanallar)
    out = np.zeros(n)
    for k in kanallar:
        out[: len(k)] += k
    tepe = float(np.max(np.abs(out))) or 1.0
    if tepe > 0.95:
        out = out / tepe * 0.95
    return out


def wav_yaz(ad, x):
    os.makedirs(HEDEF, exist_ok=True)
    yol = os.path.join(HEDEF, ad)
    veri = np.clip(x, -1.0, 1.0)
    with wave.open(yol, "wb") as f:
        f.setnchannels(1)
        f.setsampwidth(2)
        f.setframerate(SR)
        f.writeframes((veri * 32000).astype("<i2").tobytes())
    print(f"   {ad} ({os.path.getsize(yol)//1024} KB, {len(x)/SR:.2f} sn)")


# ---------------------------------------------------------------------------
# Babil'in sesleri
# ---------------------------------------------------------------------------
def vurus():
    """Tas blogun oturmasi: kisa, tok, hafif gurultulu."""
    govde = sfxr(
        0.13, "ucgen", f_bas=240.0, f_son=70.0, frekans_egrisi="ustel",
        ses=0.85, atak=0.001, sonum_gucu=5.0, tohum=11,
    )
    temas = sfxr(
        0.045, "gurultu", ses=0.42, atak=0.0005, sonum_gucu=4.0,
        alcak_gecir=0.45, tohum=12,
    )
    return karistir(govde, temas)


def mukemmel():
    """Mukemmel vurus: iki notali parlak arpej."""
    a = sfxr(0.11, "darbe", f_bas=880.0, ses=0.55, atak=0.002,
             sonum_gucu=3.5, gorev=0.35, tohum=21)
    b = sfxr(0.16, "darbe", f_bas=1320.0, ses=0.50, atak=0.002,
             sonum_gucu=3.2, gorev=0.30, tohum=22)
    c = sfxr(0.26, "sin", f_bas=1760.0, ses=0.34, atak=0.003,
             sonum_gucu=3.8, tohum=23)
    sessiz = np.zeros(int(SR * 0.055))
    return karistir(a, np.concatenate([sessiz, b]), np.concatenate([sessiz, sessiz, c]))


def altin():
    """Altin blok: yukselen parlak arpej + isilti titresimi."""
    notalar = [1046.5, 1318.5, 1568.0, 2093.0, 2637.0]
    kanallar = []
    for i, f in enumerate(notalar):
        ton = sfxr(
            0.20, "sin", f_bas=f, ses=0.44 - i * 0.04,
            atak=0.002, sonum_gucu=3.6,
            titresim_hz=18.0, titresim_derinlik=0.006,
            tohum=30 + i,
        )
        ara = np.zeros(int(SR * 0.048 * i))
        kanallar.append(np.concatenate([ara, ton]))
    return karistir(*kanallar)


def cokus():
    """Kule coktu: derin gumburtu + moloz gurultusu."""
    derin = sfxr(
        0.85, "ucgen", f_bas=130.0, f_son=32.0, frekans_egrisi="ustel",
        ses=0.95, atak=0.003, sonum_gucu=2.0, tohum=41,
    )
    moloz = sfxr(
        0.95, "gurultu", ses=0.55, atak=0.005, sonum_gucu=2.4,
        alcak_gecir=0.10, tohum=42,
    )
    catlak = sfxr(
        0.075, "gurultu", ses=0.40, atak=0.0005, sonum_gucu=2.2,
        yuksek_gecir=0.70, tohum=43,
    )
    return karistir(derin, moloz, catlak)


def basla():
    """Oyun baslangici: yumusak yukselen ucgen akor."""
    kanallar = []
    for i, f in enumerate([523.25, 784.0, 1046.5]):
        ton = sfxr(0.42, "ucgen", f_bas=f, f_son=f * 1.005, ses=0.42,
                   atak=0.012, sonum_gucu=2.6, tohum=50 + i)
        ara = np.zeros(int(SR * 0.085 * i))
        kanallar.append(np.concatenate([ara, ton]))
    return karistir(*kanallar)


def buton():
    """Arayuz tiklamasi: cok kisa darbe."""
    return sfxr(0.055, "darbe", f_bas=1200.0, f_son=520.0,
                frekans_egrisi="ustel", ses=0.55, atak=0.0008,
                sonum_gucu=5.5, gorev=0.25, tohum=61)


def kombo():
    """Kombo ping: temiz, kisa, hafif metalik."""
    temel = sfxr(0.20, "darbe", f_bas=1760.0, ses=0.50,
                 atak=0.001, sonum_gucu=4.0, gorev=0.20, tohum=71)
    ust = sfxr(0.20, "sin", f_bas=2640.0, ses=0.28,
               atak=0.001, sonum_gucu=4.4, tohum=72)
    return karistir(temel, ust)


def uyari():
    """Lanet uyarisi: alcak, kisa, tedirgin edici."""
    return sfxr(0.22, "testere", f_bas=180.0, f_son=140.0,
                ses=0.42, atak=0.004, sonum_gucu=2.8,
                titresim_hz=11.0, titresim_derinlik=0.05,
                alcak_gecir=0.35, tohum=81)


def main():
    print("▶ Prosedurel ses motoru calisiyor (sfxr tarzi)...")
    isler = [
        ("sfx_vurus.wav", vurus),
        ("sfx_mukemmel.wav", mukemmel),
        ("sfx_altin.wav", altin),
        ("sfx_cokus.wav", cokus),
        ("sfx_basla.wav", basla),
        ("sfx_buton.wav", buton),
        ("sfx_kombo.wav", kombo),
        ("sfx_uyari.wav", uyari),
    ]
    for ad, fn in isler:
        wav_yaz(ad, fn())
    print(f"✅ {len(isler)} efekt hazir: {HEDEF}")


if __name__ == "__main__":
    main()
