"""从《酒鬼女神的酒诡》官方 Steam 截图裁切图标。

素材来源：Steam 商店页（app 4150720）官方截图 ss0-ss3。
输出：
  assets/immortal/textures/gui/profession/icons/jiumo_*.png   64x64 职业/天赋/技能
  assets/jiumo/textures/gui/cards/*.png                       64x64 酒诡卡
  assets/jiumo/textures/mob_effect/*.png                      32x32 状态
"""
from PIL import Image, ImageEnhance
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ICONS = os.path.join(ROOT, "src/main/resources/assets/immortal/textures/gui/profession/icons")
CARDS = os.path.join(ROOT, "src/main/resources/assets/jiumo/textures/gui/cards")
FX = os.path.join(ROOT, "src/main/resources/assets/jiumo/textures/mob_effect")
SRC = os.environ.get("DGR_SRC", "C:/Users/21785/AppData/Local/Temp/dgr")

for d in (ICONS, CARDS, FX):
    os.makedirs(d, exist_ok=True)

ss = {i: Image.open(os.path.join(SRC, f"ss{i}.jpg")).convert("RGB") for i in range(4)}

# 裁切框（原图 1920x1080）
BOX = {
    "face": (640, 100, 1060, 520),
    "face_soft": (700, 180, 1040, 520),
    "angry": (700, 280, 1100, 680),
    "bottles": (740, 300, 1130, 680),
    "single_bottle": (900, 330, 1010, 660),
    "score": (1310, 390, 1540, 620),
    "skull": (1270, 160, 1560, 420),
    "red_badge": (300, 190, 450, 340),
    "horn": (1010, 60, 1290, 300),
    "hand": (1520, 540, 1870, 890),
    "bell": (865, 465, 995, 595),
    "glass": (1390, 430, 1600, 700),
    "threeglasses": (740, 400, 1280, 700),
    "cardface": (225, 745, 470, 1075),
    "flame": (330, 800, 470, 1000),
    "redbar": (60, 55, 530, 120),
}


def crop(src, box, size):
    im = ss[src].crop(box)
    # 居中正方形裁切
    w, h = im.size
    side = min(w, h)
    left = (w - side) // 2
    top = (h - side) // 2
    im = im.crop((left, top, left + side, top + side))
    im = im.resize((size, size), Image.LANCZOS)
    im = ImageEnhance.Color(im).enhance(1.08)
    im = ImageEnhance.Contrast(im).enhance(1.05)
    return im


def save_icon(name, src, key, size=64):
    crop(src, BOX[key], size).save(os.path.join(ICONS, name + ".png"))


def save_card(name, src, key, size=64):
    crop(src, BOX[key], size).save(os.path.join(CARDS, name + ".png"))


def save_fx(name, src, key, size=32):
    crop(src, BOX[key], size).save(os.path.join(FX, name + ".png"))


# ---- 职业 / 天赋 / 技能 ----
save_icon("jiumo_profession", 0, "face")
save_icon("jiumo_skill", 0, "glass")
save_icon("jiumo_eternal_love", 0, "face_soft")
save_icon("jiumo_goddess_wrath", 3, "angry")
save_icon("jiumo_thousand_cups", 1, "bottles")
save_icon("jiumo_valor", 1, "score")
save_icon("jiumo_last_stand", 1, "red_badge")
save_icon("jiumo_demon_favor", 0, "skull")
save_icon("jiumo_demon_horn", 0, "horn")
save_icon("jiumo_black_rabbit", 1, "single_bottle")
save_icon("jiumo_executioner", 0, "hand")
save_icon("jiumo_chain_detonate", 2, "threeglasses")

# ---- 酒诡卡 ----
save_card("inspect", 2, "cardface")
save_card("blessing", 0, "skull")
save_card("clock", 0, "bell")
save_card("cupbreak", 0, "hand")
save_card("kiss", 3, "angry")
save_card("icepick", 0, "glass")

# HUD 用 16x16 版本
CARDS16 = os.path.join(ROOT, "src/main/resources/assets/jiumo/textures/gui/cards16")
os.makedirs(CARDS16, exist_ok=True)
for name in ("inspect", "blessing", "clock", "cupbreak", "kiss", "icepick"):
    Image.open(os.path.join(CARDS, name + ".png")).resize((16, 16), Image.LANCZOS).save(
        os.path.join(CARDS16, name + ".png"))

# ---- 状态 ----
save_fx("drunk_fall", 0, "skull")
save_fx("inspect", 2, "cardface")
save_fx("heartbreak", 3, "angry")
save_fx("super_drunk", 2, "flame")
save_fx("cupbreak", 0, "hand")
save_fx("drink_sweet", 0, "glass")
save_fx("drink_flame", 2, "flame")
save_fx("drink_hell", 1, "single_bottle")
save_fx("hangover", 0, "face_soft")
save_fx("shatter", 2, "cardface")

print("icons from official art done")
