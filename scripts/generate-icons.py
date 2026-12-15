#!/usr/bin/env python3
"""Generate every app/PWA icon and splash image from the official logo.

Used by GitHub Actions (the logo is downloaded from the live website) so
the repository can be uploaded as text files only, and usable locally:

    pip install pillow
    python3 scripts/generate-icons.py [path-or-url-to-logo]

Default source: https://darkibrahim193-tech.github.io/assets/logo.webp
"""
import io
import os
import sys
import urllib.request

from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
BLACK = (10, 10, 11)


def load_logo(source):
    if source.startswith("http://") or source.startswith("https://"):
        req = urllib.request.Request(source, headers={"User-Agent": "dark-ibrahim-app-ci"})
        data = urllib.request.urlopen(req, timeout=60).read()
        return Image.open(io.BytesIO(data)).convert("RGB")
    return Image.open(source).convert("RGB")


def save(img, rel):
    path = os.path.join(ROOT, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("wrote", rel, img.size)


def main():
    source = sys.argv[1] if len(sys.argv) > 1 else \
        "https://darkibrahim193-tech.github.io/assets/logo.webp"
    src = load_logo(source)

    # Source assets
    save(src, "assets/logo.webp")
    save(src.resize((1024, 1024), Image.LANCZOS), "assets/icon.png")
    for name in ("splash.png", "splash-dark.png"):
        canvas = Image.new("RGB", (2732, 2732), BLACK)
        canvas.paste(src.resize((900, 900), Image.LANCZOS), (916, 916))
        save(canvas, f"assets/{name}")

    # PWA icons
    for name, size, pad in [("icon-192.png", 192, 0), ("icon-512.png", 512, 0),
                            ("icon-maskable-192.png", 192, 0.18),
                            ("icon-maskable-512.png", 512, 0.18),
                            ("apple-touch-icon.png", 180, 0)]:
        if pad:
            canvas = Image.new("RGB", (size, size), BLACK)
            inner = int(size * (1 - 2 * pad))
            canvas.paste(src.resize((inner, inner), Image.LANCZOS),
                         (int(size * pad), int(size * pad)))
            save(canvas, f"website-pwa/icons/{name}")
        else:
            save(src.resize((size, size), Image.LANCZOS),
                 f"website-pwa/icons/{name}")

    # Android launcher icons (all densities) + adaptive foreground
    res = "android/app/src/main/res"
    for density, (icon, fg) in {"mdpi": (48, 108), "hdpi": (72, 162),
                                "xhdpi": (96, 216), "xxhdpi": (144, 324),
                                "xxxhdpi": (192, 432)}.items():
        save(src.resize((icon, icon), Image.LANCZOS),
             f"{res}/mipmap-{density}/ic_launcher.png")
        mask = Image.new("L", (icon, icon), 0)
        ImageDraw.Draw(mask).ellipse((0, 0, icon, icon), fill=255)
        round_icon = src.resize((icon, icon), Image.LANCZOS).convert("RGBA")
        round_icon.putalpha(mask)
        save(round_icon, f"{res}/mipmap-{density}/ic_launcher_round.png")
        canvas = Image.new("RGBA", (fg, fg), (0, 0, 0, 0))
        inner = int(fg * 0.72)
        canvas.paste(src.resize((inner, inner), Image.LANCZOS),
                     ((fg - inner) // 2, (fg - inner) // 2))
        save(canvas, f"{res}/mipmap-{density}/ic_launcher_foreground.png")

    # Android splash screens
    for density, (w, h) in {"mdpi": (320, 480), "hdpi": (480, 800),
                            "xhdpi": (720, 1280), "xxhdpi": (960, 1600),
                            "xxxhdpi": (1280, 1920)}.items():
        for orient, (width, height) in [("port", (w, h)), ("land", (h, w))]:
            canvas = Image.new("RGB", (width, height), BLACK)
            side = int(min(width, height) * 0.55)
            canvas.paste(src.resize((side, side), Image.LANCZOS),
                         ((width - side) // 2, (height - side) // 2))
            save(canvas, f"{res}/drawable-{orient}-{density}/splash.png")
    canvas = Image.new("RGB", (1080, 1920), BLACK)
    canvas.paste(src.resize((594, 594), Image.LANCZOS), (243, 663))
    save(canvas, f"{res}/drawable/splash.png")
    print("All icons generated.")


if __name__ == "__main__":
    main()
