#!/usr/bin/env python3
"""Sus, ikon ve doku gorsellerini oyuna hazirlar."""
import os
from PIL import Image

PROJE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
GELEN = os.path.join(PROJE, "magaza", "gelen")
NODPI = os.path.join(PROJE, "app", "src", "main", "res", "drawable-nodpi")

def ad_normal(f):
    a = os.path.splitext(f)[0].lower()
    return "".join(c if (c.isalnum() or c == "_") else "_" for c in a)

def isle(klasor, onek, hedef, kalite=90):
    yol = os.path.join(GELEN, klasor)
    if not os.path.isdir(yol):
        return
    for f in sorted(os.listdir(yol)):
        if not f.lower().endswith((".png",".jpg",".jpeg",".webp")):
            continue
        img = Image.open(os.path.join(yol, f)).convert("RGBA")
        ow, oh = img.size
        if hedef[0] and hedef[1]:
            # Orani koru, hedefin icine sigdir
            o = min(hedef[0]/ow, hedef[1]/oh)
            img = img.resize((max(1,int(ow*o)), max(1,int(oh*o))), Image.LANCZOS)
        cikti = os.path.join(NODPI, f"{onek}_{ad_normal(f)}.webp")
        img.save(cikti, "WEBP", quality=kalite, method=6)
        kb = os.path.getsize(cikti)/1024
        print(f"  {onek}_{ad_normal(f)}.webp  {ow}x{oh} -> {img.size[0]}x{img.size[1]}  {kb:.0f}KB")

print("▶ Suslar...")
isle("sus", "sus", (640, 640))
print("▶ Ikonlar...")
isle("ikon", "ikon", (256, 256), 92)
print("▶ Dokular...")
isle("kare", "doku", (512, 512), 86)
