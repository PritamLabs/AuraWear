"""Tap an Aura Wear navigation label on the fresh CI emulator."""
import re
import subprocess
import sys
import xml.etree.ElementTree as ET

tree = ET.parse(sys.argv[1])
matches = []
for node in tree.iter("node"):
    if node.get("package") != "in.aurawear.preview":
        continue
    if node.get("text") == sys.argv[2] or node.get("content-desc") == sys.argv[2]:
        left, top, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))
        matches.append(((top + bottom) // 2, (left + right) // 2))
if not matches:
    raise SystemExit(f"Missing tab {sys.argv[2]} on the emulator")
y, x = max(matches)
subprocess.run(["adb", "shell", "input", "tap", str(x), str(y)], check=True)
