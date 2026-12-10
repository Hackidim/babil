#!/usr/bin/env bash
# Babil — cihaz uzerinde derle/kur/test dongusu (kablosuz ADB).
#
# Kullanim:
#   bash araclar/cihaz.sh tara                     # portu bul ve baglan (onerilen)
#   bash araclar/cihaz.sh esle <ip:port> <kod>    # ilk kez: adb pair
#   bash araclar/cihaz.sh baglan <ip:port>        # adb connect
#   bash araclar/cihaz.sh durum                   # bagli cihazlar
#   bash araclar/cihaz.sh kur                     # derle + kur + baslat
#   bash araclar/cihaz.sh ekran [ad]              # ekran goruntusu al
#   bash araclar/cihaz.sh dongu                   # derle+kur+baslat+ekran
#   bash araclar/cihaz.sh dokun <x> <y>           # ekrana dokun
#   bash araclar/cihaz.sh kaydir <x1> <y1> <x2> <y2> [ms]
#   bash araclar/cihaz.sh tus <KOD>               # tus gonder (HOME/BACK...)
#   bash araclar/cihaz.sh uygula                  # ekran goruntusunu goster
set -uo pipefail

PROJE="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
STUDYO="$(cd "$PROJE/../.." && pwd)"
CIKTI="$PROJE/magaza/cihaz"
mkdir -p "$CIKTI"

PAKET="com.ysfworks.babil"
AKTIVITE="$PAKET/.MainActivity"

komut="${1:-}"; shift || true

adb_hazir() {
  if ! adb devices | grep -qE "^\S+\s+device$"; then
    echo "HATA: Bagli cihaz yok. Once baglan:" >&2
    echo "  bash araclar/cihaz.sh baglan 127.0.0.1:<port>" >&2
    exit 2
  fi
}

case "$komut" in

  esle)
    ADRES="${1:?ip:port gerekli}"
    KOD="${2:?eslesme kodu gerekli}"
    adb pair "$ADRES" "$KOD"
    ;;

  baglan)
    ADRES="${1:?ip:port gerekli}"
    adb connect "$ADRES"
    sleep 1
    adb devices -l
    ;;

  tara)
    python3 "$PROJE/araclar/adb-bul.py" || exit $?
    adb devices -l
    ;;

  durum)
    adb devices -l
    echo ""
    adb shell getprop ro.product.model 2>/dev/null || true
    adb shell getprop ro.build.version.release 2>/dev/null || true
    adb shell wm size 2>/dev/null || true
    ;;

  kur)
    echo "▶ Derleniyor..."
    bash "$STUDYO/scriptler/derle.sh" "$PROJE" 2>&1 | tail -6
    APK="$(ls -1t "$STUDYO"/apk/Babil-debug-*.apk 2>/dev/null | head -1)"
    [ -z "$APK" ] && { echo "HATA: APK bulunamadi" >&2; exit 1; }
    adb_hazir
    echo "▶ Kuruluyor: $(basename "$APK")"
    adb install -r -d "$APK" 2>&1 | tail -3
    echo "▶ Baslatiliyor..."
    adb shell am force-stop "$PAKET" 2>/dev/null
    adb shell monkey -p "$PAKET" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1 \
      || adb shell am start -n "$AKTIVITE" >/dev/null 2>&1
    sleep 2
    echo "✅ Uygulama acik."
    ;;

  ekran)
    adb_hazir
    AD="${1:-ekran-$(date +%H%M%S)}"
    YOL="$CIKTI/$AD.png"
    adb exec-out screencap -p > "$YOL" 2>/dev/null
    if [ ! -s "$YOL" ]; then
      echo "HATA: Ekran goruntusu alinamadi (MIUI'de 'USB hata ayiklama (Guvenlik ayarlari)' acik olmali)." >&2
      exit 3
    fi
    # olcekle kucult (token tasarrufu)
    if command -v magick >/dev/null 2>&1; then
      magick "$YOL" -resize 480x "$CIKTI/$AD-kucuk.png"
      echo "✅ $CIKTI/$AD-kucuk.png"
      rm -f "$YOL"
      echo "$CIKTI/$AD-kucuk.png" > "$CIKTI/son-ekran.txt"
    else
      echo "✅ $YOL"
      echo "$YOL" > "$CIKTI/son-ekran.txt"
    fi
    ;;

  dokun)
    adb_hazir
    adb shell input tap "${1:?x}" "${2:?y}"
    ;;

  kaydir)
    adb_hazir
    adb shell input swipe "${1:?x1}" "${2:?y1}" "${3:?x2}" "${4:?y2}" "${5:-300}"
    ;;

  tus)
    adb_hazir
    adb shell input keyevent "${1:?tus kodu}"
    ;;

  kayit)
    # video kaydi: ekranda 5 saniyelik oynanis
    adb_hazir
    AD="${1:-kayit-$(date +%H%M%S)}"
    adb shell screenrecord --time-limit "${2:-6}" --size 480x960 "/sdcard/$AD.mp4"
    adb pull "/sdcard/$AD.mp4" "$CIKTI/$AD.mp4" >/dev/null 2>&1
    adb shell rm -f "/sdcard/$AD.mp4"
    echo "✅ $CIKTI/$AD.mp4"
    ;;

  dongu)
    bash "$0" kur || exit 1
    sleep 1
    bash "$0" ekran
    ;;

  uygula)
    if [ -f "$CIKTI/son-ekran.txt" ]; then
      cat "$CIKTI/son-ekran.txt"
    else
      echo "Henuz ekran goruntusu yok." >&2
      exit 1
    fi
    ;;

  *)
    sed -n '2,20p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'
    ;;
esac
