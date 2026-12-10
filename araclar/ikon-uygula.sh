#!/usr/bin/env bash
# AI ile uretilen tek bir kare ikonu alip tum Android ikon boyutlarina,
# adaptive icon katmanlarina ve magaza gorsellerine donusturur.
#
# Kullanim:
#   bash araclar/ikon-uygula.sh magaza/gelen/ikon.png
#   bash araclar/ikon-uygula.sh magaza/gelen/ikon.png magaza/gelen/feature.png
set -euo pipefail

PROJE="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
RES="$PROJE/app/src/main/res"
DEPO="$PROJE/magaza"
IS="$PROJE/araclar/is"
mkdir -p "$IS" "$DEPO" "$RES/drawable-nodpi" "$RES/mipmap-anydpi-v26"

KAYNAK="${1:-$DEPO/gelen/ikon.png}"
FEATURE="${2:-}"

if [ ! -f "$KAYNAK" ]; then
  echo "HATA: kaynak ikon bulunamadi: $KAYNAK" >&2
  echo "  Gorseli su klasore kaydet: $DEPO/gelen/ikon.png" >&2
  exit 1
fi

echo "▶ Kaynak: $KAYNAK"
magick identify "$KAYNAK" | head -1

# ---------------------------------------------------------------- 1) kare taban
# Kaynak kare degilse ortadan kare kirp.
KENAR=$(magick identify -format "%[fx:min(w,h)]" "$KAYNAK")
echo "▶ Kare taban: ${KENAR}px"
magick "$KAYNAK" -gravity center -crop "${KENAR}x${KENAR}+0+0" +repage \
  -resize 1024x1024 "$IS/_kare.png"

# ---------------------------------------------------------------- 2) klasik ikon
declare -A BOYUT=( [mdpi]=48 [hdpi]=72 [xhdpi]=96 [xxhdpi]=144 [xxxhdpi]=192 )
for yogunluk in mdpi hdpi xhdpi xxhdpi xxxhdpi; do
  b="${BOYUT[$yogunluk]}"
  # kenarlari hafif yuvarlat (eski Android'ler icin)
  yaricap=$(awk "BEGIN{printf \"%d\", $b*0.18}")
  magick "$IS/_kare.png" -resize "${b}x${b}" \
    \( +clone -alpha extract \
       -draw "fill black polygon 0,0 0,$yaricap $yaricap,0 fill white circle $yaricap,$yaricap $yaricap,0" \
       \( +clone -flip \) -compose Multiply -composite \
       \( +clone -flop \) -compose Multiply -composite \
    \) -alpha off -compose CopyOpacity -composite \
    "$RES/mipmap-$yogunluk/ic_launcher.png"
  cp "$RES/mipmap-$yogunluk/ic_launcher.png" \
     "$RES/mipmap-$yogunluk/ic_launcher_round.png"
  echo "   mipmap-$yogunluk/ic_launcher.png (${b}px)"
done

# ---------------------------------------------------------------- 3) adaptive
# Android 8+ : arka plan = gorselin kendisi, on plan = seffaf
# (108dp tuval; guvenli alan ortadaki ~66dp)
magick "$IS/_kare.png" -resize 432x432 \
  -modulate 88,105,100 "$RES/drawable-nodpi/ic_launcher_arka.png"
magick -size 432x432 xc:none "$RES/drawable-nodpi/ic_launcher_on.png"
echo "   adaptive katmanlari (432px)"

cat > "$RES/mipmap-anydpi-v26/ic_launcher.xml" <<'XML'
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_arka" />
    <foreground android:drawable="@drawable/ic_launcher_on" />
</adaptive-icon>
XML

cat > "$RES/mipmap-anydpi-v26/ic_launcher_round.xml" <<'XML'
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_arka" />
    <foreground android:drawable="@drawable/ic_launcher_on" />
</adaptive-icon>
XML
echo "   mipmap-anydpi-v26/(ic_launcher|ic_launcher_round).xml"

# ---------------------------------------------------------------- 4) magaza ikonu
# Play/Samsung/Amazon: 512x512, seffaf olmayan, kare
magick "$IS/_kare.png" -resize 512x512 -alpha remove -alpha off \
  "$DEPO/ikon-512.png"
echo "   magaza/ikon-512.png"

# ---------------------------------------------------------------- 5) feature graphic
if [ -n "$FEATURE" ] && [ -f "$FEATURE" ]; then
  echo "▶ Feature graphic: $FEATURE"
  magick "$FEATURE" -resize 1024x500^ -gravity center -extent 1024x500 \
    -alpha remove -alpha off "$DEPO/feature-1024x500.png"
  echo "   magaza/feature-1024x500.png"
fi

rm -f "$IS/_kare.png"
rmdir "$IS" 2>/dev/null || true
echo "✅ Ikonlar uygulandi. Simdi: ms-derle projeler/Babil"
