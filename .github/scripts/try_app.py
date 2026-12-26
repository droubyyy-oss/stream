"""Installs the APK on the running emulator, finishes the first setup and takes screenshots."""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = "com.droubyyy.nemostream"
OUT = Path("shots")
OUT.mkdir(exist_ok=True)


def adb(*args, check=False):
    return subprocess.run(["adb", *args], capture_output=True, check=check).stdout


def nodes():
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    try:
        return list(ET.fromstring(adb("exec-out", "cat", "/sdcard/ui.xml")).iter("node"))
    except ET.ParseError:
        return []


def shot(name):
    (OUT / f"{name}.png").write_bytes(adb("exec-out", "screencap", "-p"))
    texts = [t for n in nodes() for t in (n.get("text"), n.get("content-desc")) if t]
    print(f"== {name}: {texts}", flush=True)
    return texts


def tap(matches):
    for node in nodes():
        if matches(node):
            x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds")))
            adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
            return True
    return False


print(adb("install", "-g", sys.argv[1], check=True).decode())
adb("root")
time.sleep(5)
adb("wait-for-device")
adb("logcat", "-c")
adb("shell", "monkey", "-p", PACKAGE, "-c", "android.intent.category.LAUNCHER", "1")
time.sleep(35)
shot("1-first-start")

for step in range(8):
    if not tap(lambda n: n.get("resource-id", "").endswith("/next_btt")):
        break
    time.sleep(4)
    shot(f"2-setup-{step + 1}")

time.sleep(20)
shot("3-home")
adb("shell", "am", "force-stop", PACKAGE)
adb("shell", "monkey", "-p", PACKAGE, "-c", "android.intent.category.LAUNCHER", "1")
time.sleep(35)
home = shot("4-home-after-restart")

files = adb("shell", "find", f"/data/data/{PACKAGE}/files/Extensions", "-name", "*.cs3").decode()
log = adb("logcat", "-d").decode(errors="replace")
crashes = [line for line in log.splitlines() if "AndroidRuntime" in line]
(OUT / "log.txt").write_text(
    "\n".join(line for line in log.splitlines() if re.search(r"AndroidRuntime|PluginManager|ApiError|safe ", line)),
    encoding="utf-8",
)
print("extensions:", files)
print("crash lines:", crashes[:30])

ok = ".cs3" in files and "Feature films" in home and not any("FATAL" in line for line in crashes)
print("RESULT:", "ok" if ok else "FAILED")
sys.exit(0 if ok else 1)
