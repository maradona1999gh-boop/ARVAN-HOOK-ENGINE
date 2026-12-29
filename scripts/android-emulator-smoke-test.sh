#!/usr/bin/env bash
set -Eeuo pipefail

PACKAGE_ID="${APP_PACKAGE_ID:-com.arvan.hookengine}"
APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
OUT="test-results"

mkdir -p "$OUT"

test -s "$APK_PATH" || { echo "APK not found: $APK_PATH" >&2; exit 1; }

echo "Waiting for Android emulator..."
adb wait-for-device
for attempt in $(seq 1 90); do
  BOOTED="$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')"
  [ "$BOOTED" = "1" ] && break
  sleep 2
done
[ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = "1" ] || {
  echo "Android emulator did not finish booting." >&2
  exit 1
}

echo "Installing $APK_PATH"
adb install -r "$APK_PATH"
adb shell pm path "$PACKAGE_ID" | tee "$OUT/package-install.txt"

echo "Launching $PACKAGE_ID"
adb logcat -c
adb shell am force-stop "$PACKAGE_ID" || true
adb shell monkey -p "$PACKAGE_ID" -c android.intent.category.LAUNCHER 1
sleep 15

if ! adb shell pidof "$PACKAGE_ID" > "$OUT/app-process.txt"; then
  adb logcat -d -v time > "$OUT/logcat.txt"
  echo "Application process is not running after launch." >&2
  exit 1
fi

adb shell screencap -p /sdcard/arvan-screen.png
adb pull /sdcard/arvan-screen.png "$OUT/arvan-screen.png"
adb shell uiautomator dump /sdcard/arvan-ui.xml >/dev/null
adb pull /sdcard/arvan-ui.xml "$OUT/arvan-ui.xml"
adb logcat -d -v time > "$OUT/logcat.txt"

if grep -E "FATAL EXCEPTION|Process: ${PACKAGE_ID}" "$OUT/logcat.txt" >/dev/null; then
  echo "A fatal Android exception was detected after app launch." >&2
  exit 1
fi

test -s "$OUT/arvan-screen.png"
test -s "$OUT/arvan-ui.xml"

cat > "$OUT/summary.md" <<EOF
# ARVAN HOOK ENGINE — Android emulator smoke test

- Package: $PACKAGE_ID
- APK installed: yes
- Launcher activity invoked: yes
- App process alive after 15 seconds: yes
- Screenshot captured: arvan-screen.png
- UI hierarchy captured: arvan-ui.xml
- Logcat captured: logcat.txt
- Fatal exception detected: no

This verifies installation, launch, process survival, and basic UI rendering on an Android 15 (API 35) emulator. It is not a complete manual QA of every feature.
EOF

cat "$OUT/summary.md"
