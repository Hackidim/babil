#!/usr/bin/env bash
# Babil — ikon ve magaza gorsellerini ImageMagick ile uretir.
# Kullanim: bash araclar/gorseller.sh
set -euo pipefail

PROJE="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
RES="$PROJE/app/src/main/res"
DEPO="$PROJE/magaza"
IS="$PROJE/araclar/is"
mkdir -p "$IS" "$DEPO" "$RES/drawable-nodpi"

# 1024x1024 sanal tuval uzerinde ziggurat.
# Kademe i: yarim genislik HW[i], ust kenar UST[i], alt kenar ALT[i]
HW=(312 262 212 162 112)
UST=(686 572 458 344 230)
ALT=(800 686 572 458 344)
KAPI_HW=26

say() { awk "BEGIN{printf \"%.2f\", $1}"; }

# ---------------------------------------------------------------- arka plan
arka_plan() {
  local boy="$1" cikti="$2"
  magick -size "${boy}x${boy}" gradient:'#0B0616-#2A1137' "$IS/_bg0.png"
  magick -size "${boy}x${boy}" radial-gradient:'rgba(122,58,99,0.55)-rgba(0,0,0,0)' \
    "$IS/_bg1.png"
  magick "$IS/_bg0.png" "$IS/_bg1.png" -compose over -composite "$IS/_bg2.png"

  local yildiz="" i x y r
  for i in $(seq 1 40); do
    x=$(( (i * 7919 + 104729) % boy ))
    y=$(( (i * 6271 + 31337) % (boy * 68 / 100) ))
    r=$(( 1 + (i * 13) % 2 ))
    yildiz+=" circle $x,$y $((x + r)),$y"
  done
  magick "$IS/_bg2.png" -stroke none -fill 'rgba(255,255,255,0.20)' \
    -draw "$yildiz" "$cikti"
  rm -f "$IS/_bg0.png" "$IS/_bg1.png" "$IS/_bg2.png"
}

# ---------------------------------------------------------------- ziggurat
# $1 boy, $2 olcek, $3 cikti, $4 zemin(1/0)
ziggurat() {
  local boy="$1" olcek="$2" cikti="$3" zemin="${4:-1}"
  local m; m=$(say "$boy * $olcek / 1024")

  # sanal koordinat -> piksel
  px() { say "$boy / 2 + ($1 - 512) * $m"; }
  py() { say "$boy / 2 + ($1 - 528) * $m"; }

  # --- 1) siluet maskesi: kademe dikdortgenleri
  local maske="" i
  for i in 0 1 2 3 4; do
    local hw="${HW[$i]}" u="${UST[$i]}" a="${ALT[$i]}"
    maske+=" roundrectangle $(px $((512-hw))),$(py $u) $(px $((512+hw))),$(py $a) $(say "5*$m"),$(say "5*$m")"
  done

  magick -size "${boy}x${boy}" xc:black -fill white -stroke none \
    -draw "$maske" "$IS/_maske.png"

  # --- 2) altin govde (dikey gradyan)
  local gy0 gy1
  gy0=$(py 210); gy1=$(py 810)
  magick -size "${boy}x${boy}" gradient:'#FFF3C8-#C86C0C' \
    -rotate 0 "$IS/_gold.png"

  # --- 3) kademe detaylari: ust isik + alt golge
  local isik="" golge="" krozet
  for i in 0 1 2 3 4; do
    local hw="${HW[$i]}" u="${UST[$i]}" a="${ALT[$i]}"
    isik+=" rectangle $(px $((512-hw))),$(py $u) $(px $((512+hw))),$(say "$(py $u) + 18*$m")"
    golge+=" rectangle $(px $((512-hw))),$(say "$(py $a) - 14*$m") $(px $((512+hw))),$(py $a)"
  done

  magick "$IS/_gold.png" -stroke none \
    -fill 'rgba(255,250,222,0.42)' -draw "$isik" \
    -fill 'rgba(108,50,4,0.42)' -draw "$golge" \
    "$IS/_gold2.png"

  # --- 4) ustten alta isik perdesi
  magick -size "${boy}x${boy}" gradient:'rgba(255,255,255,0.20)-rgba(0,0,0,0.10)' \
    "$IS/_perde.png"
  magick "$IS/_gold2.png" "$IS/_perde.png" -compose over -composite "$IS/_gold3.png"

  # --- 5) maske uygula
  magick "$IS/_gold3.png" "$IS/_maske.png" -alpha off \
    -compose CopyOpacity -composite "$IS/_govde.png"

  # --- 6) sicak isik
  magick -size "${boy}x${boy}" xc:none \
    -fill 'rgba(255,168,40,0.30)' \
    -draw "circle $(px 512),$(py 700) $(px 512),$(say "$(py 700) - $boy*0.30")" \
    -blur 0x$(say "$boy*0.05") "$IS/_glow.png"

  # --- 7) tapinak kapisi (uste yakin, en ust kademede)
  local kx1 kx2 ky1 ky2
  kx1=$(px $((512-KAPI_HW))); kx2=$(px $((512+KAPI_HW)))
  ky1=$(py 296); ky2=$(py 342)

  if [ "$zemin" = "1" ]; then
    arka_plan "$boy" "$IS/_zemin.png"
    magick "$IS/_zemin.png" "$IS/_glow.png" -compose over -composite "$IS/_a.png"
  else
    magick "$IS/_glow.png" "$IS/_a.png"
  fi

  magick "$IS/_a.png" "$IS/_govde.png" -compose over -composite \
    -stroke none -fill 'rgba(38,16,4,0.88)' \
    -draw "roundrectangle $kx1,$ky1 $kx2,$ky2 $(say "6*$m"),$(say "6*$m")" \
    "$cikti"

  rm -f "$IS/_maske.png" "$IS/_gold.png" "$IS/_gold2.png" "$IS/_gold3.png" \
        "$IS/_perde.png" "$IS/_govde.png" "$IS/_glow.png" "$IS/_zemin.png" "$IS/_a.png" \

}

echo "▶ Ikonlar uretiliyor (ImageMagick)..."

declare -A BOYUT=( [mdpi]=48 [hdpi]=72 [xhdpi]=96 [xxhdpi]=144 [xxxhdpi]=192 )
for yogunluk in mdpi hdpi xhdpi xxhdpi xxxhdpi; do
  b="${BOYUT[$yogunluk]}"
  ziggurat "$b" 0.92 "$RES/mipmap-$yogunluk/ic_launcher.png" 1
  echo "   mipmap-$yogunluk/ic_launcher.png (${b}px)"
done

ziggurat 432 0.58 "$RES/drawable-nodpi/ic_launcher_on.png" 0
arka_plan 432 "$RES/drawable-nodpi/ic_launcher_arka.png"
echo "   adaptive on/arka katmanlari"

ziggurat 512 0.86 "$DEPO/ikon-512.png" 1
echo "   magaza/ikon-512.png"

rmdir "$IS" 2>/dev/null || true
echo "✅ Ikonlar hazir."
