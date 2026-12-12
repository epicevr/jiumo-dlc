"""生成酒魔 DLC 的占位图标（职业/天赋/技能 64x64，状态 32x32）。"""
from PIL import Image, ImageDraw
import math
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ICON_DIR = os.path.join(ROOT, "src/main/resources/assets/immortal/textures/gui/profession/icons")
FX_DIR = os.path.join(ROOT, "src/main/resources/assets/jiumo/textures/mob_effect")
os.makedirs(ICON_DIR, exist_ok=True)
os.makedirs(FX_DIR, exist_ok=True)


def base(size, top, bottom):
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    px = im.load()
    for y in range(size):
        t = y / max(1, size - 1)
        r = int(top[0] * (1 - t) + bottom[0] * t)
        g = int(top[1] * (1 - t) + bottom[1] * t)
        b = int(top[2] * (1 - t) + bottom[2] * t)
        for x in range(size):
            px[x, y] = (r, g, b, 255)
    # 圆角遮罩
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, size - 1, size - 1], radius=size // 5, fill=255)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.paste(im, (0, 0), mask)
    return out


def stroke(d, size, color, width):
    d.rounded_rectangle([1, 1, size - 2, size - 2], radius=size // 5, outline=color, width=width)


def icon(name, top, bottom, emblem, size=64):
    im = base(size, top, bottom)
    d = ImageDraw.Draw(im)
    s = size / 64.0
    emblem(d, s, size)
    stroke(d, size, (255, 255, 255, 70), max(1, int(2 * s)))
    im.save(os.path.join(ICON_DIR, name + ".png"))


def fx(name, top, bottom, emblem, size=32):
    im = base(size, top, bottom)
    d = ImageDraw.Draw(im)
    s = size / 64.0
    emblem(d, s, size)
    im.save(os.path.join(FX_DIR, name + ".png"))


# ---------------- 徽记 ----------------
def wine_glass(d, s, size):
    c = (245, 235, 240, 235)
    d.polygon([(22 * s, 14 * s), (42 * s, 14 * s), (34 * s, 34 * s), (30 * s, 34 * s)], fill=c)
    d.rectangle([30.5 * s, 34 * s, 33.5 * s, 46 * s], fill=c)
    d.rectangle([24 * s, 46 * s, 40 * s, 49 * s], fill=c)
    d.ellipse([6 * s, 6 * s, 14 * s, 14 * s], fill=(255, 120, 120, 220))


def three_glasses(d, s, size):
    c = (255, 235, 200, 235)
    for cx in (20, 32, 44):
        d.polygon([((cx - 5) * s, 24 * s), ((cx + 5) * s, 24 * s),
                   ((cx + 3) * s, 38 * s), ((cx - 3) * s, 38 * s)], fill=c)
        d.rectangle([(cx - 0.8) * s, 38 * s, (cx + 0.8) * s, 46 * s], fill=c)
    d.rectangle([12 * s, 46 * s, 52 * s, 49 * s], fill=c)


def heart(d, s, size):
    c = (255, 120, 150, 240)
    d.ellipse([16 * s, 18 * s, 32 * s, 34 * s], fill=c)
    d.ellipse([32 * s, 18 * s, 48 * s, 34 * s], fill=c)
    d.polygon([(16 * s, 28 * s), (48 * s, 28 * s), (32 * s, 50 * s)], fill=c)


def slashes(d, s, size):
    c = (255, 220, 120, 240)
    for i, x in enumerate((24, 32, 40)):
        d.polygon([((x - 3) * s, 14 * s), ((x + 3) * s, 14 * s),
                   ((x - 1) * s, 50 * s), ((x - 6) * s, 50 * s)], fill=c)


def cups(d, s, size):
    c = (240, 210, 140, 235)
    for cx, cy in ((24, 26), (40, 26), (32, 40)):
        d.ellipse([(cx - 9) * s, (cy - 9) * s, (cx + 9) * s, (cy + 9) * s], outline=c, width=int(3 * s))


def chevrons(d, s, size):
    c = (255, 230, 150, 240)
    for i in range(3):
        y = (18 + i * 12) * s
        d.polygon([(20 * s, (y + 8) * s), (32 * s, y), (44 * s, (y + 8) * s),
                   (44 * s, (y + 14) * s), (32 * s, (y + 6) * s), (20 * s, (y + 14) * s)], fill=c)


def shield(d, s, size):
    c = (200, 220, 255, 240)
    d.polygon([(32 * s, 12 * s), (48 * s, 20 * s), (46 * s, 40 * s), (32 * s, 52 * s),
               (18 * s, 40 * s), (16 * s, 20 * s)], fill=c)
    d.polygon([(32 * s, 20 * s), (32 * s, 44 * s), (24 * s, 36 * s), (22 * s, 24 * s)],
              fill=(140, 80, 110, 235))


def eye(d, s, size):
    c = (255, 220, 120, 240)
    d.ellipse([12 * s, 22 * s, 52 * s, 42 * s], outline=c, width=int(3 * s))
    d.ellipse([27 * s, 27 * s, 37 * s, 37 * s], fill=c)
    d.ellipse([30 * s, 30 * s, 34 * s, 34 * s], fill=(40, 10, 20, 255))


def horn(d, s, size):
    c = (255, 160, 120, 240)
    d.polygon([(20 * s, 50 * s), (26 * s, 16 * s), (34 * s, 30 * s), (44 * s, 24 * s),
               (42 * s, 50 * s)], fill=c)


def rabbit(d, s, size):
    c = (235, 235, 245, 240)
    d.ellipse([20 * s, 8 * s, 28 * s, 40 * s], fill=c)
    d.ellipse([36 * s, 8 * s, 44 * s, 40 * s], fill=c)
    d.ellipse([22 * s, 34 * s, 42 * s, 54 * s], fill=c)


def blade(d, s, size):
    c = (240, 240, 250, 245)
    d.polygon([(36 * s, 10 * s), (44 * s, 16 * s), (26 * s, 46 * s), (20 * s, 50 * s),
               (22 * s, 42 * s)], fill=c)
    d.line([(30 * s, 40 * s), (42 * s, 52 * s)], fill=(200, 120, 100, 240), width=int(3 * s))


def chain(d, s, size):
    c = (255, 210, 120, 240)
    d.ellipse([12 * s, 24 * s, 32 * s, 44 * s], outline=c, width=int(3 * s))
    d.ellipse([32 * s, 24 * s, 52 * s, 44 * s], outline=c, width=int(3 * s))


def droplet(d, s, size):
    c = (255, 180, 200, 240)
    d.polygon([(32 * s, 12 * s), (42 * s, 30 * s), (32 * s, 50 * s), (22 * s, 30 * s)], fill=c)


def flame(d, s, size):
    c = (255, 150, 60, 240)
    d.polygon([(32 * s, 10 * s), (42 * s, 32 * s), (36 * s, 48 * s), (28 * s, 48 * s),
               (22 * s, 32 * s)], fill=c)
    d.polygon([(32 * s, 24 * s), (36 * s, 38 * s), (28 * s, 38 * s)], fill=(255, 240, 160, 240))


def clock(d, s, size):
    c = (190, 200, 255, 240)
    d.ellipse([14 * s, 14 * s, 50 * s, 50 * s], outline=c, width=int(3 * s))
    d.line([(32 * s, 32 * s), (32 * s, 20 * s)], fill=c, width=int(3 * s))
    d.line([(32 * s, 32 * s), (42 * s, 36 * s)], fill=c, width=int(3 * s))


def broken_cup(d, s, size):
    c = (200, 220, 255, 240)
    d.polygon([(22 * s, 22 * s), (42 * s, 22 * s), (36 * s, 42 * s), (28 * s, 42 * s)], fill=c)
    d.line([(18 * s, 48 * s), (46 * s, 48 * s)], fill=c, width=int(2 * s))
    d.line([(34 * s, 14 * s), (28 * s, 30 * s), (36 * s, 34 * s)], fill=(255, 120, 140, 240),
           width=int(2 * s))


def lips(d, s, size):
    c = (255, 90, 130, 245)
    d.ellipse([14 * s, 26 * s, 50 * s, 40 * s], fill=c)
    d.polygon([(14 * s, 33 * s), (32 * s, 22 * s), (50 * s, 33 * s), (32 * s, 46 * s)], fill=c)


def ice_pick(d, s, size):
    c = (170, 230, 255, 245)
    d.polygon([(40 * s, 10 * s), (46 * s, 16 * s), (24 * s, 44 * s), (18 * s, 48 * s),
               (22 * s, 40 * s)], fill=c)
    d.ellipse([10 * s, 10 * s, 20 * s, 20 * s], fill=c)


def shatter_icon(d, s, size):
    c = (210, 210, 220, 240)
    d.polygon([(32 * s, 10 * s), (42 * s, 30 * s), (32 * s, 54 * s), (22 * s, 30 * s)], fill=c)
    d.line([(32 * s, 10 * s), (32 * s, 54 * s)], fill=(80, 60, 70, 240), width=int(2 * s))


def hangover(d, s, size):
    c = (170, 170, 180, 240)
    d.arc([16 * s, 20 * s, 48 * s, 48 * s], 200, 340, fill=c, width=int(4 * s))
    d.ellipse([28 * s, 30 * s, 36 * s, 38 * s], fill=c)


# ---------------- 职业 / 天赋 / 技能 ----------------
icon("jiumo_profession", (110, 20, 45), (40, 8, 22), wine_glass)
icon("jiumo_skill", (120, 30, 40), (60, 12, 24), three_glasses)
icon("jiumo_eternal_love", (140, 30, 60), (60, 10, 30), heart)
icon("jiumo_goddess_wrath", (120, 20, 30), (50, 6, 16), slashes)
icon("jiumo_thousand_cups", (90, 50, 30), (40, 20, 20), cups)
icon("jiumo_valor", (110, 40, 20), (50, 16, 10), chevrons)
icon("jiumo_last_stand", (40, 40, 70), (18, 18, 34), shield)
icon("jiumo_demon_favor", (80, 20, 40), (30, 8, 20), eye)
icon("jiumo_demon_horn", (90, 30, 30), (40, 10, 14), horn)
icon("jiumo_black_rabbit", (40, 30, 50), (16, 12, 26), rabbit)
icon("jiumo_executioner", (70, 30, 40), (24, 12, 20), blade)
icon("jiumo_chain_detonate", (110, 60, 20), (50, 24, 10), chain)

# ---------------- 状态 ----------------
fx("drunk_fall", (120, 20, 50), (50, 8, 24), droplet, 32)
fx("inspect", (140, 110, 30), (60, 46, 16), eye, 32)
fx("heartbreak", (140, 30, 60), (60, 10, 30), heart, 32)
fx("super_drunk", (160, 40, 20), (70, 16, 10), flame, 32)
fx("cupbreak", (50, 60, 90), (22, 26, 44), broken_cup, 32)
fx("drink_sweet", (150, 70, 100), (60, 26, 42), heart, 32)
fx("drink_flame", (150, 60, 20), (60, 20, 8), flame, 32)
fx("drink_hell", (60, 12, 26), (24, 6, 14), three_glasses, 32)
fx("hangover", (80, 80, 90), (30, 30, 38), hangover, 32)
fx("shatter", (90, 90, 100), (36, 36, 44), shatter_icon, 32)

print("icons done")
