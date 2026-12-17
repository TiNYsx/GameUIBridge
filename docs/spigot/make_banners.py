# GameUI Bridge Spigot images: 1000x170 section banners + resource icon, WelcomeAds layout, brick colours.
from PIL import Image, ImageDraw, ImageFont
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = sys.argv[1] if len(sys.argv) > 1 else HERE
os.makedirs(OUT, exist_ok=True)
BG = (232, 203, 179); INK = (90, 36, 24); SHADOW = (176, 112, 90); MID = (196, 128, 100); WHITE = (252, 241, 230)
FONT = ImageFont.truetype(os.path.join(HERE, 'tiny5.woff'), 8)   # Tiny5 (OFL) - pixel perfect at size 8

ICON = [   # 16 x 16 bridge with GameUI's cursor under it; I = ink, M = mid, W = light
    "................",
    "................",
    "IIIIIIIIIIIIIIII",
    "IMMMMMMMMMMMMMMI",
    "IIIIIIIIIIIIIIII",
    "IMMMII....IIMMMI",
    "IMMI..I.....IMMI",
    "IMI...II.....IMI",
    "IMI...IWI....IMI",
    "IMI...IWWI...IMI",
    "IMI...IWWWI..IMI",
    "IMI...IWWWWI.IMI",
    "IIII..IWWIII.III",
    "......IWI.......",
    "......II........",
    "................",
]
COL = {'I': INK, 'M': MID, 'W': WHITE}

def icon(img, x0, y0, s=1, shadow=True):
    d = ImageDraw.Draw(img)
    for y, row in enumerate(ICON):
        for x, ch in enumerate(row):
            if ch == 'I' and shadow and (y + 1 >= len(ICON) or ICON[y + 1][x] == '.'):
                d.rectangle([x0 + x * s, y0 + (y + 1) * s, x0 + x * s + s - 1, y0 + (y + 1) * s + s - 1], fill=SHADOW)
    for y, row in enumerate(ICON):
        for x, ch in enumerate(row):
            if ch in COL: d.rectangle([x0 + x * s, y0 + y * s, x0 + x * s + s - 1, y0 + y * s + s - 1], fill=COL[ch])

TS = 8   # text pixel size in the final image
IS = 5   # icon pixel size in the final image

def text_layer(s):
    x0, y0, x1, y1 = FONT.getbbox(s)
    t = Image.new('RGBA', (x1 - x0 + 2, y1 - y0 + 2), (0, 0, 0, 0)); d = ImageDraw.Draw(t); d.fontmode = '1'
    for dx in (0,): d.text((dx - x0, 1 - y0), s, font=FONT, fill=SHADOW)   # drop shadow, 1 pixel down
    for dx in (0,): d.text((dx - x0, -y0), s, font=FONT, fill=INK)
    return t.resize((t.width * TS, t.height * TS), Image.NEAREST)

def banner(title, name, with_icon=False):
    img = Image.new('RGB', (1000, 170), BG)
    t = text_layer(title)
    if with_icon:
        ic = Image.new('RGBA', (16, 17), (0, 0, 0, 0)); icon(ic, 0, 0)
        ic = ic.resize((16 * IS, 17 * IS), Image.NEAREST)
        top = (170 - (ic.height - 2 * IS + t.height)) // 2
        img.paste(ic, ((1000 - ic.width) // 2, top - 2 * IS), ic)
        img.paste(t, ((1000 - t.width) // 2, top + ic.height - 2 * IS), t)
    else:
        img.paste(t, ((1000 - t.width) // 2, (170 - t.height) // 2 + TS // 2), t)
    img.save(f'{OUT}/{name}.png')

banner('GameUI Bridge', 'banner', with_icon=True)
banner('Information', 'information')
banner('Features', 'features')
banner('Installation', 'installation')
banner('Thank you!', 'end')

for size in (96, 512):
    s = size // 18; ic = Image.new('RGB', (size, size), BG)
    off = (size - 16 * s) // 2; icon(ic, off, off + s // 2, s)
    ic.save(f'{OUT}/icon_{size}.png')
