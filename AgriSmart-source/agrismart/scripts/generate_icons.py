#!/usr/bin/env python3
"""Generate AgriSmart launcher icons (green sprout/leaf motif) at all densities."""
from PIL import Image, ImageDraw
import os

OUT = "/home/z/my-project/agrismart/app-android/res"

# Densities: (dir, size)
DENSITIES = [
    ("mipmap-mdpi", 48),
    ("mipmap-hdpi", 72),
    ("mipmap-xhdpi", 96),
    ("mipmap-xxhdpi", 144),
    ("mipmap-xxxhdpi", 192),
]

GREEN_DARK = (27, 94, 32)     # #1B5E20
GREEN = (46, 125, 50)         # #2E7D32
GREEN_LIGHT = (102, 187, 106) # #66BB6A
LIME = (220, 231, 117)        # subtle leaf highlight
BG = (18, 46, 24)             # darker radial bg


def draw_icon(size: int, rounded: bool = False) -> Image.Image:
    S = 4  # supersample factor
    n = size * S
    img = Image.new("RGBA", (n, n), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    # Background: vertical gradient dark->green
    for y in range(n):
        t = y / n
        r = int(BG[0] + (GREEN_DARK[0] - BG[0]) * t)
        g = int(BG[1] + (GREEN_DARK[1] - BG[1]) * t)
        b = int(BG[2] + (GREEN_DARK[2] - BG[2]) * t)
        d.line([(0, y), (n, y)], fill=(r, g, b, 255))

    # Soil arc at bottom
    d.ellipse([n * -0.25, n * 0.86, n * 1.25, n * 1.5], fill=(62, 39, 35, 255))

    # Stem (curved sprout)
    stem_w = n * 0.045
    sx, sy = n * 0.50, n * 0.88
    ex, ey = n * 0.52, n * 0.42
    d.line([(sx, sy), (n * 0.51, n * 0.65), (ex, ey)], fill=GREEN_LIGHT, width=int(stem_w), joint="curve")

    # Left leaf
    leaf_l = [(n * 0.50, n * 0.60), (n * 0.26, n * 0.52), (n * 0.17, n * 0.30), (n * 0.38, n * 0.27), (n * 0.52, n * 0.44)]
    d.polygon(leaf_l, fill=GREEN)
    # Right leaf (larger)
    leaf_r = [(n * 0.53, n * 0.42), (n * 0.68, n * 0.20), (n * 0.88, n * 0.28), (n * 0.84, n * 0.50), (n * 0.55, n * 0.60)]
    d.polygon(leaf_r, fill=GREEN_LIGHT)

    # Water drop on right leaf
    cx, cy, r = n * 0.74, n * 0.36, n * 0.055
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(79, 195, 247, 230))

    # Small circuit dots (IoT feel) top-left
    for (fx, fy, fr) in [(0.18, 0.14, 0.025), (0.27, 0.10, 0.018), (0.13, 0.24, 0.018)]:
        rr = n * fr
        d.ellipse([n * fx - rr, n * fy - rr, n * fx + rr, n * fy + rr], outline=(LIME[0], LIME[1], LIME[2], 220), width=max(1, int(n * 0.008)))

    if rounded:
        mask = Image.new("L", (n, n), 0)
        dm = ImageDraw.Draw(mask)
        dm.rounded_rectangle([0, 0, n - 1, n - 1], radius=int(n * 0.22), fill=255)
        img.putalpha(mask)

    return img.resize((size, size), Image.LANCZOS)


def main():
    for dirname, size in DENSITIES:
        outdir = os.path.join(OUT, dirname)
        os.makedirs(outdir, exist_ok=True)
        draw_icon(size).save(os.path.join(outdir, "ic_launcher.png"))
        draw_icon(size, rounded=True).save(os.path.join(outdir, "ic_launcher_round.png"))
    # 512 for store / README
    os.makedirs(os.path.join(OUT, "..", "..", "docs", "img"), exist_ok=True)
    draw_icon(512, rounded=True).save("/home/z/my-project/agrismart/docs/img/icon-512.png")
    print("icons written")


if __name__ == "__main__":
    main()
