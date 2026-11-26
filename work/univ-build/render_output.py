# -*- coding: utf-8 -*-
"""把命令输出渲染成终端样式 PNG（内容原样，注明为输出渲染图）"""
import sys
from PIL import Image, ImageDraw, ImageFont

def render(text, out, title="命令输出"):
    lines = text.rstrip("\n").split("\n")
    W, LH, PAD = 1180, 22, 24
    H = PAD * 2 + 36 + LH * len(lines) + 8
    img = Image.new("RGB", (W, H), (12, 12, 14))
    d = ImageDraw.Draw(img)
    try:
        font = ImageFont.truetype("C:/Windows/Fonts/consola.ttf", 15)
        fcn = ImageFont.truetype("C:/Windows/Fonts/msyh.ttc", 13)
    except Exception:
        font = ImageFont.load_default()
        fcn = font
    # 标题栏
    d.rectangle([0, 0, W, 34], fill=(32, 34, 38))
    d.text((PAD, 8), title + "   （命令输出渲染图 · 内容原样非屏幕截图）", font=fcn, fill=(150, 200, 255))
    y = 46
    for ln in lines:
        color = (220, 220, 220)
        if "PASS" in ln or "0 条目" in ln or "可疑:0" in ln or "PONG" in ln or "告警" in ln and "0" in ln:
            color = (140, 255, 160)
        if ln.startswith("$") or ln.startswith("PS>") or ln.startswith("[SCAN]"):
            color = (255, 210, 120)
        d.text((PAD, y), ln, font=font, fill=color)
        y += LH
    img.save(out)
    print("RENDERED", out)

if __name__ == "__main__":
    text = open(sys.argv[1], encoding="utf-8", errors="ignore").read()
    render(text, sys.argv[2], sys.argv[3] if len(sys.argv) > 3 else "命令输出")
