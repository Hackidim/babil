#!/bin/sh
set -x
mkdir -p cikti

adb shell settings put global hide_error_dialogs 1 || true
# Immersive mod onay diyalogunu ("Viewing full screen - Got it") bastir
adb shell settings put secure immersive_mode_confirmations confirmed || true
adb shell settings put global policy_control immersive.full=* || true
adb shell am force-stop com.google.android.apps.nexuslauncher 2>/dev/null || true

echo "=== Cihaz ==="
adb shell wm size > cikti/cihaz.txt
adb shell wm density >> cikti/cihaz.txt
cat cikti/cihaz.txt

echo "=== Derle ==="
sh ./gradlew :app:assembleDebug --stacktrace || exit 1
APK=$(ls app/build/outputs/apk/debug/*.apk | head -1)
echo "APK=$APK"
[ -z "$APK" ] && exit 1

echo "=== Kur ==="
adb install -r "$APK" || exit 1

echo "=== Ac ==="
adb shell am force-stop com.ysfworks.babil
adb logcat -c
adb shell am start -n com.ysfworks.babil/.MainActivity
sleep 3

BOY=$(adb shell wm size | tr -d '\r' | sed 's/.*: //')
GEN=$(echo "$BOY" | cut -d'x' -f1)
YUK=$(echo "$BOY" | cut -d'x' -f2)
OX=$((GEN / 2))
echo "Ekran ${GEN}x${YUK}"

echo "=== 01 acilis ==="
adb exec-out screencap -p > cikti/01-acilis.png
sleep 2

echo "=== 02 menu ==="
adb exec-out screencap -p > cikti/02-menu.png

echo "=== BASLA (ekranin %62'si) ==="
adb shell input tap "$OX" $((YUK * 52 / 100))
sleep 2
adb exec-out screencap -p > cikti/03-oyun.png

echo "=== 12 blok ==="
i=0
while [ $i -lt 12 ]; do
  adb shell input tap "$OX" $((YUK * 66 / 100))
  sleep 0.45
  i=$((i + 1))
done
adb exec-out screencap -p > cikti/04-oyun-12blok.png

echo "=== duraklat ==="
adb shell input keyevent KEYCODE_BACK 2>/dev/null || true
sleep 1
adb exec-out screencap -p > cikti/05-durum.png

echo "=== logcat ==="
adb logcat -d > cikti/logcat.txt
if grep -E "FATAL EXCEPTION|E/AndroidRuntime" cikti/logcat.txt > /dev/null; then
  echo "!!! CRASH !!!"
  grep -E "FATAL EXCEPTION|E/AndroidRuntime" -A 25 cikti/logcat.txt | head -60
else
  echo "Crash yok"
fi
ls -la cikti/
