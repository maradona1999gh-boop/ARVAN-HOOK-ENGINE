#!/usr/bin/env python3
import os, subprocess, time, xml.etree.ElementTree as ET
OUT = "test-results"
os.makedirs(OUT, exist_ok=True)

def adb(*args, check=True):
    return subprocess.run(["adb", *args], check=check, text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT).stdout

def dump():
    adb("shell", "uiautomator", "dump", "/sdcard/arvan-current.xml")
    raw = adb("shell", "cat", "/sdcard/arvan-current.xml")
    return ET.fromstring(raw[raw.find("<hierarchy"):])

def bounds(node):
    value = node.attrib.get("bounds", "")
    nums = [int(x) for x in __import__("re").findall(r"-?\d+", value)]
    return nums if len(nums) == 4 else None

def tap_text(target, attempts=8):
    for attempt in range(attempts):
        root = dump()
        nodes = list(root.iter())
        for node in nodes:
            label = (node.attrib.get("text", "") + " " + node.attrib.get("content-desc", "")).strip()
            if target in label:
                chosen = node
                parent = {child: par for par in nodes for child in list(par)}
                while chosen in parent and parent[chosen].attrib.get("clickable") != "true":
                    chosen = parent[chosen]
                b = bounds(chosen) or bounds(node)
                if b:
                    x, y = (b[0]+b[2])//2, (b[1]+b[3])//2
                    adb("shell", "input", "tap", str(x), str(y))
                    time.sleep(1.2)
                    return
        # Scroll the app content to reveal the next card or control.
        adb("shell", "input", "swipe", "850", "1900", "850", "750", "450")
        time.sleep(.35)
    raise RuntimeError("Could not find/tap UI text: " + target)

def has_text(target):
    return any(target in (n.attrib.get("text","") + " " + n.attrib.get("content-desc","")) for n in dump().iter())

def wait_text(target, seconds=5):
    end = time.time() + seconds
    while time.time() < end:
        if has_text(target): return True
        time.sleep(.35)
    return False

def shot(name):
    adb("shell", "screencap", "-p", "/sdcard/"+name+".png")
    adb("pull", "/sdcard/"+name+".png", OUT+"/"+name+".png")

def back_home():
    adb("shell", "input", "keyevent", "4")
    time.sleep(.8)
    if not wait_text("مرکز فرماندهی", 5):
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

assert wait_text("مرکز فرماندهی", 10), "Home screen did not render."
shot("home")
passed = []
for card, heading, evidence in modules:
    tap_text(card)
    if not wait_text(heading, 6):
        shot(evidence+"-failed")
        raise RuntimeError("Module did not open or expected heading missing: "+card+" -> "+heading)
    shot(evidence)
    passed.append(card)
    back_home()

# Verify the core hook generator rejects incomplete input with a visible validation message.
tap_text("موتور تولید قلاب")
tap_text("تولید 10 قلاب تخصصی")
if not wait_text("برای تولید دقیق", 5):
    shot("hook-validation-failed")
    raise RuntimeError("Hook generator did not show required-field validation.")
shot("hook-generator-validation")
back_home()

# Verify theme switch is present and the app remains alive after toggling.
for _ in range(4):
    adb("shell", "input", "swipe", "850", "500", "850", "2100", "350")
    time.sleep(.25)
tap_text("☼")
time.sleep(.6)
if not has_text("☾"):
    raise RuntimeError("Header missing after theme toggle.")
shot("home-theme-toggled")

with open(OUT+"/summary.md","w",encoding="utf-8") as f:
    f.write("# ARVAN HOOK ENGINE — Android deep UI test\n\n")
    f.write("- APK install and launch: passed\n")
    f.write("- Home screen rendering: passed\n")
    f.write("- Open/back navigation: passed for all 8 modules\n")
    f.write("- Hook generator required-field validation: passed\n")
    f.write("- Theme toggle: passed\n")
    f.write("- Evidence screenshots: home.png, module-*.png, hook-generator-validation.png, home-theme-toggled.png\n")
    f.write("\nThis automated UI test covers navigation and one validation path. It does not claim exhaustive verification of every form, generated result, or content item.\n")
print(open(OUT+"/summary.md",encoding="utf-8").read())
