#!/usr/bin/env python3
"""生成“热点”启动图标的透明前景和交付预览图。"""

from pathlib import Path

from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).resolve().parents[1]
FONT_PATH = "/System/Library/Fonts/STHeiti Medium.ttc"
RED = "#F04438"
WHITE = "#FFFFFF"
OUTLINE = "#E8E8E8"


def centered_text(draw, canvas_size, text, font, fill):
    box = draw.textbbox((0, 0), text, font=font)
    width = box[2] - box[0]
    height = box[3] - box[1]
    x = (canvas_size - width) / 2 - box[0]
    y = (canvas_size - height) / 2 - box[1]
    draw.text((x, y), text, font=font, fill=fill)


def make_foreground():
    # 自适应图标的文字限定在安全区，避免被圆形或圆角方形启动器蒙版裁切。
    size = 432
    image = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    draw.rectangle((0, 140, size, 292), fill=RED)
    font = ImageFont.truetype(FONT_PATH, 104)
    centered_text(draw, size, "热点", font, WHITE)
    target = ROOT / "app/src/main/res/drawable-nodpi/ic_launcher_foreground.png"
    target.parent.mkdir(parents=True, exist_ok=True)
    image.save(target, optimize=True)


def make_preview():
    size = 1024
    image = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    icon_box = (32, 32, size - 32, size - 32)
    draw.rounded_rectangle(icon_box, radius=220, fill=WHITE, outline=OUTLINE, width=4)
    # 用户指定只有中部横带保留红色，上下区域保持纯白。
    draw.rectangle((32, 344, size - 32, 680), fill=RED)
    font = ImageFont.truetype(FONT_PATH, 268)
    centered_text(draw, size, "热点", font, WHITE)
    target = ROOT / "dist/hot_everyday-icon-v0.2.2.png"
    target.parent.mkdir(parents=True, exist_ok=True)
    image.save(target, optimize=True)


if __name__ == "__main__":
    make_foreground()
    make_preview()
