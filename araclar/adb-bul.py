#!/usr/bin/env python3
"""
Kablosuz hata ayiklamayi otomatik bulup baglanir.

adbd rastgele bir portta dinler; bu betik localhost'u tarar, buldugu
ADB portuna baglanmayi dener. Wi-Fi acikken calistirilmalidir.

Kullanim: python3 araclar/adb-bul.py
"""

import asyncio
import subprocess
import sys

PORT_ARALIKLARI = [
    (30000, 50000),   # adbd kablosuz varsayilan
    (5555, 5600),     # klasik adb tcpip
]
YAYGIN = [5037, 5555, 5556, 5554, 4444]


async def acik_mi(port: int, sem) -> bool:
    async with sem:
        try:
            r, w = await asyncio.wait_for(
                asyncio.open_connection("127.0.0.1", port), timeout=0.30
            )
            w.close()
            try:
                await w.wait_closed()
            except Exception:
                pass
            return True
        except Exception:
            return False


async def tara() -> list[int]:
    sem = asyncio.Semaphore(800)
    adaylar = list(YAYGIN)
    for ilk, son in PORT_ARALIKLARI:
        adaylar.extend(range(ilk, son))
    sonuclar = await asyncio.gather(*(acik_mi(p, sem) for p in adaylar))
    return sorted({p for p, ok in zip(adaylar, sonuclar) if ok})


def adb(*args: str) -> subprocess.CompletedProcess:
    return subprocess.run(["adb", *args], capture_output=True, text=True)


def bagli_mi() -> str | None:
    out = adb("devices").stdout
    for satir in out.splitlines()[1:]:
        parcalar = satir.split()
        if len(parcalar) >= 2 and parcalar[1] == "device":
            return parcalar[0]
    return None


def main() -> int:
    mevcut = bagli_mi()
    if mevcut:
        print(f"Zaten bagli: {mevcut}")
        return 0

    print("▶ Portlar taraniyor...")
    portlar = asyncio.run(tara())
    if not portlar:
        print("HATA: Acik ADB portu bulunamadi.")
        print("  • Wi-Fi acik mi?")
        print("  • Ayarlar > Gelistirici secenekleri > Kablosuz hata ayiklama acik mi?")
        print("  • Once eslestirme yaptin mi? (Kablosuz hata ayiklama > Cihazi eslestir)")
        return 2

    print(f"  Acik portlar: {portlar}")

    for port in portlar:
        if port == 5037:      # kendi sunucumuz
            continue
        print(f"▶ Deneniyor 127.0.0.1:{port}")
        sonuc = adb("connect", f"127.0.0.1:{port}")
        if "connected" in (sonuc.stdout + sonuc.stderr):
            if bagli_mi():
                print(f"✅ Baglandi: 127.0.0.1:{port}")
                return 0

    print("HATA: Portlar acik ama ADB kabul etmedi.")
    print("  Cihazi yeniden eslestirmen gerekebilir.")
    return 3


if __name__ == "__main__":
    sys.exit(main())
