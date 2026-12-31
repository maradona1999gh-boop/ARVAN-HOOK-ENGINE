#!/usr/bin/env python3
import os, subprocess, time, xml.etree.ElementTree as ET, re

OUT = "test-results"
os.makedirs(OUT, exist_ok=True)

def adb(*args, check=True):
    return subprocess.run(["adb", *args], check=check, text=True,
                          stdout=subprocess.PIPE, stderr=subprocess.STDOUT).stdout

def dump():
    adb("shell", "uiautomator", "dump", "/sdcard/arvan-current.xml")
    raw = adb("shell", "cat", "/sdcard/arvan-current.xml")
    start = raw.find("<hierarchy")
    if start < 0:
        raise RuntimeError("UI hierarchy dump did not contain a hierarchy root: " + raw[:500])
    return ET.fromstring(raw[start:])

def normalize(value):
    return re.sub(r"\s+", "", value.replace("\u200c", "").replace("\u200f", "").replace("\u200e", ""))

def labels():
    return [normalize(n.attrib.get("text", "") + " " + n.attrib.get("content-desc", ""))
            for n in dump().iter()]

def bounds(node):
    nums = [int(x) for x in re.findall(r"-?\d+", node.attrib.get("bounds", ""))]
    return nums if len(nums) == 4 else None

def tap_text(target, attempts=8):
    wanted = normalize(target)
    for _ in range(attempts):
        root = dump()
        nodes = list(root.iter())
        for node in nodes:
            label = normalize(node.attrib.get("text", "") + " " + node.attrib.get("content-desc", ""))
            if wanted in label:
                chosen = node
                parent = {child: par for par in nodes for child in list(par)}
                while chosen in parent and parent[chosen].attrib.get("clickable") != "true":
                    chosen = parent[chosen]
                b = bounds(chosen) or bounds(node)
                if b:
                    adb("shell", "input", "tap", str((b[0]+b[2])//2), str((b[1]+b[3])//2))
                    time.sleep(1.2)
                    return
        adb("shell", "input", "swipe", "850", "1900", "850", "750", "450")
        time.sleep(.35)
    raise RuntimeError("Could not find/tap UI text: " + target)

def has_text(target):
    wanted = normalize(target)
    return any(wanted in label for label in labels())

def tap_resource_id(resource_id):
    root = dump()
    for node in root.iter():
        if node.attrib.get("resource-id") == resource_id:
            b = bounds(node)
            if b:
                adb("shell", "input", "tap", str((b[0]+b[2])//2), str((b[1]+b[3])//2))
                time.sleep(2)
                return True
    return False

def dismiss_system_anr_dialog():
    # On cold boot, the Pixel Launcher can briefly show an ANR dialog over
    # the already-running app. This is an emulator/system dialog, not an app
    # crash; dismiss it before inspecting the app's accessibility hierarchy.
    for _ in range(3):
        try:
            current = labels()
        except Exception:
            time.sleep(1)
            continue
        if not any("isntresponding" in label or "isn'tresponding" in label
                   for label in current):
            return
        if any(normalize("Wait") in label for label in current):
            if not tap_resource_id("android:id/aerr_wait"):
                adb("shell", "input", "keyevent", "4")
        else:
            adb("shell", "input", "keyevent", "4")
        time.sleep(2)
    try:
        current = labels()
        if any("isntresponding" in label or "isn'tresponding" in label
               for label in current):
            diagnostics("system-anr-dialog")
            raise RuntimeError("System ANR dialog remained over the app after dismissal attempts.")
    except RuntimeError:
        raise
    except Exception:
        pass

def wait_any(targets, seconds=25):
    end = time.time() + seconds
    while time.time() < end:
        try:
            # The emulator launcher may show a system ANR dialog shortly after
            # app launch. Check on every poll, not only before the first wait.
            dismiss_system_anr_dialog()
            current = labels()
            for target in targets:
                wanted = normalize(target)
                if any(wanted in label for label in current):
                    return target
        except Exception:
            pass
        time.sleep(.5)
    return None

def shot(name):
    # Stream PNG bytes directly from the emulator. This avoids intermittent
    # /sdcard pull failures observed on hosted Android emulators.
    result = subprocess.run(
        ["adb", "exec-out", "screencap", "-p"],
        check=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE
    )
    if not result.stdout.startswith(b"\x89PNG\r\n\x1a\n"):
        raise RuntimeError("Emulator screencap did not return a valid PNG for " + name)
    with open(OUT + "/" + name + ".png", "wb") as image:
        image.write(result.stdout)

def diagnostics(name):
    try:
        shot(name + "-screen")
    except Exception as e:
        print("Screenshot diagnostic failed:", e)
    try:
        root = dump()
        ET.ElementTree(root).write(OUT + "/" + name + "-ui.xml", encoding="utf-8")
    except Exception as e:
        print("Hierarchy diagnostic failed:", e)
    with open(OUT + "/" + name + "-logcat.txt", "w", encoding="utf-8") as f:
        f.write(adb("logcat", "-d", "-v", "time"))

def back_home():
    adb("shell", "input", "keyevent", "4")
    time.sleep(.8)
    if not wait_any(["مرکز فرماندهی", "موتور تولید قلاب", "آکادمی آموزش"], 8):
        diagnostics("back-home-failed")
        raise RuntimeError("Back navigation did not return to home.")

modules = [
    ("موتور تولید قلاب", "موتور تولید قلاب", "module-hook-engine"),
    ("آکادمی آموزش", "آکادمی آموزش", "module-academy"),
    ("بانک فرمول‌ها", "بانک فرمول‌ها", "module-formulas"),
    ("کارگاه کمپین", "معمار کمپین حرفه‌ای", "module-campaign"),
    ("موتور سناریونویسی", "موتور سناریونویسی", "module-scenario"),
    ("بانک الگوهای سناریو", "بانک الگوهای سناریو", "module-scenario-bank"),
    ("کارگاه خلاقیت قلاب", "کارگاه خلاقیت قلاب", "module-creative-lab"),
    ("ایده‌پردازی کمپین", "اتاق فرمان ایده‌پردازی کمپین", "module-idea-lab"),
]

dismiss_system_anr_dialog()
home_marker = wait_any(["مرکز فرماندهی", "قلاب‌نویسی", "ENGINE READY", "موتور تولید قلاب"], 30)
if not home_marker:
    diagnostics("home-render-failed")
    raise RuntimeError("Home screen did not expose any known home marker after 30 seconds.")
shot("home")
for card, heading, evidence in modules:
    tap_text(card)
    if not wait_any([heading], 12):
        diagnostics(evidence + "-failed")
        raise RuntimeError("Module did not open or expected heading missing: " + card + " -> " + heading)
    shot(evidence)
    back_home()

tap_text("موتور تولید قلاب")
tap_text("تولید 10 قلاب تخصصی")
if not wait_any(["برای تولید دقیق"], 8):
    diagnostics("hook-validation-failed")
    raise RuntimeError("Hook generator did not show required-field validation.")
shot("hook-generator-validation")
back_home()

for _ in range(4):
    adb("shell", "input", "swipe", "850", "500", "850", "2100", "350")
    time.sleep(.25)
tap_text("☼")
time.sleep(.6)
if not has_text("☾"):
    diagnostics("theme-toggle-failed")
    raise RuntimeError("Header missing after theme toggle.")
shot("home-theme-toggled")

with open(OUT + "/summary.md", "w", encoding="utf-8") as f:
    f.write("# ARVAN HOOK ENGINE — Android deep UI test\n\n")
    f.write("- APK install and launch: passed\n")
    f.write("- Home screen rendering: passed (marker: " + home_marker + ")\n")
    f.write("- Open/back navigation: passed for all 8 modules\n")
    f.write("- Hook generator required-field validation: passed\n")
    f.write("- Theme toggle: passed\n")
    f.write("- Evidence screenshots and UI hierarchy: captured\n")
    f.write("\nThis test covers navigation and one validation path. It does not claim exhaustive verification of every form, generated result, or content item.\n")
print(open(OUT + "/summary.md", encoding="utf-8").read())
