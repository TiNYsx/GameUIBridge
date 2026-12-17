"""Render the editable GameUIBridge artwork family. Requires Pillow.

Run from any directory: py -3.14 docs/spigot/v2/source/render.py
The bitmap alphabet is stored in lettering.json; there is no system font dependency.
"""
from pathlib import Path
import json
from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
OUT = HERE.parent
BG = "#E8CBB3"
INK = "#5A2418"
SHADOW = "#B0705A"
LIGHT = "#FCF1E6"
GLYPHS = json.loads((HERE / "lettering.json").read_text(encoding="utf-8"))


def lettering(text, scale=5, shadow=True):
    widths = [3 if ch == " " else len(GLYPHS[ch][0]) for ch in text]
    total_width = sum(widths) + max(0, len(text) - 1)
    mask = Image.new("RGBA", (total_width, 8 if shadow else 7))
    draw = ImageDraw.Draw(mask)
    if shadow:
        x = 0
        for ch, width in zip(text, widths):
            if ch != " ":
                for y, row in enumerate(GLYPHS[ch]):
                    for dx, value in enumerate(row):
                        if value == "1":
                            draw.point((x + dx, y + 1), fill=SHADOW)
            x += width + 1
    x = 0
    for ch, width in zip(text, widths):
        if ch != " ":
            for y, row in enumerate(GLYPHS[ch]):
                for dx, value in enumerate(row):
                    if value == "1":
                        draw.point((x + dx, y), fill=INK)
        x += width + 1
    return mask.resize((total_width * scale, mask.height * scale), Image.Resampling.NEAREST)


def symbol(scale=1):
    """A clicking computer mouse with a plus to its right, on a 32 x 28 grid."""
    art = Image.new("RGBA", (32, 28))
    draw = ImageDraw.Draw(art)
    # Stepped silhouette and a one-pixel downward shadow.
    body = [(10, 6, 15, 25), (8, 8, 17, 23), (6, 10, 19, 21)]
    for left, top, right, bottom in body:
        draw.rectangle((left, top + 1, right, bottom + 1), fill=SHADOW)
    for bounds in body:
        draw.rectangle(bounds, fill=INK)
    draw.rectangle((10, 8, 15, 23), fill=LIGHT)
    draw.rectangle((8, 10, 17, 21), fill=LIGHT)
    # Two buttons, with the left button visibly pressed.
    draw.rectangle((8, 10, 11, 14), fill=SHADOW)
    draw.rectangle((12, 8, 13, 14), fill=INK)
    draw.rectangle((8, 15, 17, 16), fill=INK)
    # Three crisp click marks above and to the left of the pressed button.
    draw.rectangle((1, 8, 3, 9), fill=INK)
    draw.rectangle((3, 3, 4, 4), fill=INK)
    draw.rectangle((5, 5, 6, 6), fill=INK)
    draw.rectangle((9, 1, 10, 3), fill=INK)
    # A separate, clearly readable plus on the right.
    draw.rectangle((26, 14, 28, 20), fill=SHADOW)
    draw.rectangle((24, 16, 30, 18), fill=SHADOW)
    draw.rectangle((26, 13, 28, 19), fill=INK)
    draw.rectangle((24, 15, 30, 17), fill=INK)
    return art.resize((32 * scale, 28 * scale), Image.Resampling.NEAREST)


def centered(canvas, art, top):
    assert art.width <= canvas.width, "Artwork exceeds canvas"
    assert 0 <= top and top + art.height <= canvas.height, "Artwork is clipped"
    canvas.alpha_composite(art, ((canvas.width - art.width) // 2, top))


def save(canvas, name):
    canvas.convert("RGB").save(OUT / name, optimize=True)


def render():
    hero = Image.new("RGBA", (1000, 170), BG)
    centered(hero, symbol(3), 8)
    centered(hero, lettering("GameUI Bridge"), 101)
    save(hero, "banner.png")
    for title, name in [
        ("Information", "information.png"),
        ("Functions", "functions.png"),
        ("Installation & Commands", "installation.png"),
        ("Thank you!", "end.png"),
    ]:
        canvas = Image.new("RGBA", (1000, 170), BG)
        centered(canvas, lettering(title), 67)
        save(canvas, name)
    # Each icon uses whole logical pixels and comfortable canvas margins.
    for size in (96, 512):
        scale = max(1, round(size / 36))
        canvas = Image.new("RGBA", (size, size), BG)
        art = symbol(scale)
        visible = art.getbbox()
        top = (size - (visible[3] - visible[1])) // 2 - visible[1]
        centered(canvas, art, top)
        save(canvas, f"icon_{size}.png")


if __name__ == "__main__":
    render()
