#!/bin/sh
# Draws release.html: sh tools/release_poster/render.sh <changelog image.webp> <telegram image.jpg>
# Needs Chrome (or CHROME=path), Python with Pillow and the internet (font).
cd "$(dirname "$0")" || exit 1
C="${CHROME:-C:/Program Files/Google/Chrome/Application/chrome.exe}"
T=$(mktemp -d); W=$(cygpath -m "$T" 2>/dev/null || echo "$T"); H=$(pwd -W 2>/dev/null || pwd)
draw() { "$C" --headless=new --disable-gpu --hide-scrollbars --allow-file-access-from-files --user-data-dir="$W/$1" \
  --default-background-color=00000000 --window-size="$2" --virtual-time-budget=8000 --screenshot="$W/$1.png" "file:///$H/release.html#$1" 2>/dev/null; }
draw changelog 1800,2776 & draw telegram 1080,1350 & wait
python -c "
import sys
from PIL import Image
Image.open(sys.argv[1]+'/changelog.png').convert('RGBA').save(sys.argv[2],quality=88)
Image.open(sys.argv[1]+'/telegram.png').convert('RGB').save(sys.argv[3],quality=93)" "$W" "$1" "$2"
rm -rf "$T"
