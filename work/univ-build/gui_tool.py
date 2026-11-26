# -*- coding: utf-8 -*-
"""GUI 自动化工具：截图 / 裁锚点 / 模板匹配 / 点击 / 按键
用法:
  python gui_tool.py snap <out.png>
  python gui_tool.py crop <src.png> <x1> <y1> <x2> <y2> <out.png>
  python gui_tool.py find <anchor.png> [conf]
  python gui_tool.py click <x> <y> | dclick | rclick
  python gui_tool.py findclick <anchor.png> [conf] [clicks=1|2|3]
  python gui_tool.py key <pyautogui keys, e.g. "enter" or "ctrl,a">
  python gui_tool.py type <text>
"""
import sys, time
import pyautogui

pyautogui.FAILSAFE = False
pyautogui.PAUSE = 0.15


def snap(out):
    pyautogui.screenshot(out)
    print("SNAP", out)


def crop(src, x1, y1, x2, y2, out):
    from PIL import Image
    Image.open(src).crop((int(x1), int(y1), int(x2), int(y2))).save(out)
    print("CROP", out, (int(x1), int(y1), int(x2), int(y2)))


def find(anchor, conf=0.8):
    pos = pyautogui.locateCenterOnScreen(anchor, confidence=float(conf), grayscale=True)
    if pos is None:
        print("NOT-FOUND")
        return 1
    print("FOUND", pos.x, pos.y)
    return 0


def findclick(anchor, conf=0.8, clicks=1):
    pos = pyautogui.locateCenterOnScreen(anchor, confidence=float(conf), grayscale=True)
    if pos is None:
        print("NOT-FOUND")
        return 1
    print("CLICK", pos.x, pos.y, "clicks=", clicks)
    pyautogui.click(pos.x, pos.y, clicks=int(clicks), interval=0.12)
    return 0


def main():
    cmd = sys.argv[1]
    a = sys.argv[2:]
    if cmd == "snap":
        snap(a[0])
    elif cmd == "crop":
        crop(a[0], a[1], a[2], a[3], a[4], a[5])
    elif cmd == "find":
        sys.exit(find(a[0], a[1] if len(a) > 1 else 0.8))
    elif cmd == "findclick":
        sys.exit(findclick(a[0], a[1] if len(a) > 1 else 0.8, a[2] if len(a) > 2 else 1))
    elif cmd == "click":
        pyautogui.click(int(a[0]), int(a[1]))
        print("CLICKED")
    elif cmd == "dclick":
        pyautogui.doubleClick(int(a[0]), int(a[1]))
        print("DCLICKED")
    elif cmd == "rclick":
        pyautogui.rightClick(int(a[0]), int(a[1]))
        print("RCLICKED")
    elif cmd == "key":
        parts = a[0].split(",")
        if len(parts) > 1:
            pyautogui.hotkey(*parts)
        else:
            pyautogui.press(a[0])
        print("KEY", a[0])
    elif cmd == "type":
        pyautogui.typewrite(a[0], interval=0.03)
        print("TYPED")
    else:
        print("UNKNOWN", cmd)
        sys.exit(2)


if __name__ == "__main__":
    main()
