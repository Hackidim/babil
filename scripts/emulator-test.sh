#!/bin/sh
# GitHub Actions emulatorunde oyunu kurup test eder, ekran goruntusu toplar.
# android-emulator-runner her satiri ayri shell'de calistirdigi icin
# mantik bu dosyada toplandi.
set -x

mkdir -p cikti

echo "=== Hata diyaloglarini kapat (emulator kaynakli ANR) ==="
adb shell settings put global hide_error_dialogs 1 || true
adb shell settings put secure anr_show_background 0 || true
# Launcher'i durdur: ANR diyalogu dokunuslari yutmasin
adb shell am force-stop com.google.android.apps.nexuslauncher 2>/dev/null || true
adb shell am force-stop com.android.launcher3 2>/dev/null || true

echo "=== Cihaz bilgisi ==="
adb shell wm size > cikti/cihaz.txt
adb shell wm density >> cikti/cihaz.txt
adb shell getprop ro.build.version.sdk >> cikti/cihaz.txt
cat cikti/cihaz.txt

echo "=== APK derle ==="
sh ./gradlew :app:assembleDebug --stacktrace || exit 1

APK=$(ls app/build/outputs/apk/debug/*.apk | head -1)
echo "APK=$APK"
[ -z "$APK" ] && { echo "APK bulunamadi"; exit 1; }

echo "=== Kur ==="
adb install -r "$APK" || exit 1

echo "=== Ac ==="
adb shell am force-stop com.ysfworks.babil
adb logcat -c
adb shell am start -n com.ysfworks.babil/.MainActivity
sleep 8

echo "=== MENU ekran goruntusu ==="
adb exec-out screencap -p > cikti/01-menu.png

# Uygulama onplanda mi? Degilse tekrar ac.
ONPLAN=$(adb shell dumpsys activity activities 2>/dev/null | grep -c "topResumedActivity.*babil" || echo 0)
if [ "$ONPLAN" = "0" ]; then
  echo "Uygulama onplanda degil, yeniden aciliyor"
  adb shell am start -n com.ysfworks.babil/.MainActivity
  sleep 5
  adb exec-out screencap -p > cikti/01b-menu.png
fi

echo "=== Crash kontrolu (acilis) ==="
adb logcat -d > cikti/logcat-acilis.txt
if grep -q "FATAL EXCEPTION" cikti/logcat-acilis.txt; then
  echo "!!! ACILISTA CRASH VAR !!!"
  grep -A 30 "FATAL EXCEPTION" cikti/logcat-acilis.txt
fi

echo "=== Ekran boyutu ==="
BOY=$(adb shell wm size | tr -d '\r' | sed 's/.*: //')
GEN=$(echo "$BOY" | cut -d'x' -f1)
YUK=$(echo "$BOY" | cut -d'x' -f2)
echo "Genislik=$GEN Yukseklik=$YUK"

# Buton dikey konumu: ekranin ~%57'si
BUT_Y=$((YUK * 57 / 100))
ORTA_X=$((GEN / 2))
OYUN_Y=$((YUK * 62 / 100))
echo "Dokunma noktalari: buton=($ORTA_X,$BUT_Y) oyun=($ORTA_X,$OYUN_Y)"

echo "=== Dokun: BASLA ==="
adb shell input tap "$ORTA_X" "$BUT_Y"
sleep 4
adb exec-out screencap -p > cikti/02-oyun.png

echo "=== 12 blok birak ==="
i=0
while [ $i -lt 12 ]; do
  adb shell input tap "$ORTA_X" "$OYUN_Y"
  sleep 0.5
  i=$((i + 1))
done
adb exec-out screencap -p > cikti/03-oyun-12blok.png

echo "=== 24 blok daha (lanet esigine yaklas) ==="
i=0
while [ $i -lt 24 ]; do
  adb shell input tap "$ORTA_X" "$OYUN_Y"
  sleep 0.38
  i=$((i + 1))
done
adb exec-out screencap -p > cikti/04-oyun-uzun.png

echo "=== Oyun sonu / tekrar ==="
adb shell input tap "$ORTA_X" "$OYUN_Y"
sleep 1
adb exec-out screencap -p > cikti/05-durum.png

echo "=== Tum logcat ==="
adb logcat -d > cikti/logcat-tam.txt

echo "=== Hata ayikla ==="
if grep -E "FATAL EXCEPTION|ANR in|E/AndroidRuntime" cikti/logcat-tam.txt > /dev/null; then
  echo "!!! HATA BULUNDU !!!"
  grep -E "FATAL EXCEPTION|ANR in|E/AndroidRuntime" -A 15 cikti/logcat-tam.txt | head -80
else
  echo "Crash/ANR yok"
fi

echo "=== Uretilen dosyalar ==="
ls -la cikti/
