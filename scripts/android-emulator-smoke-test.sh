#!/usr/bin/env bash
set -Eeuo pipefail

PACKAGE_ID="\${APP_PACKAGE_ID:-com.arvan.hookengine}"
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
sleep 5

python3 scripts/android-emulator-deep-test.py

adb shell pidof "$PACKAGE_ID" | tee "$OUT/app-process.txt"
adb logcat -d -v time > "$OUT/logcat.txt"
if grep -E "FATAL EXCEPTION|Process: \${PACKAGE_ID}" "$OUT/logcat.txt" >/dev/null; then
  echo "A fatal Android exception was detected." >&2
  exit 1
fi

test -s "$OUT/home.png"
test -s "$OUT/module-hook-engine.png"
test -s "$OUT/module-academy.png"
test -s "$OUT/module-formulas.png"
test -s "$OUT/module-campaign.png"
test -s "$OUT/module-scenario.png"
test -s "$OUT/module-scenario-bank.png"
test -s "$OUT/module-creative-lab.png"
test -s "$OUT/module-idea-lab.png"
test -s "$OUT/hook-generator-validation.png"

cat >> "$OUT/summary.md" <<EOF
- Fatal exception detected: no
- Logcat captured: yes
EOF
cat "$OUT/summary.md"
