# -*- coding: utf-8 -*-
"""Follow-up: remove passText/combo from GridPane before re-adding at a new row."""
import io

P = "D:/" + chr(20912) + chr(34638) + chr(20108) + chr(24320) + "/work/decompiled-src/net/rebeyond/behinder/ui/controller/MainController.java"

src = io.open(P, encoding="utf-8").read()
lines = src.split("\n")

targets = [
    "                vpsInfoPane.add(passText, 1, 3);",
    "                vpsInfoPane.add(passText, 1, 7);",
    "                vpsInfoPane.add(this.transProtocolCombo, 1, 3);",
]

for t in targets:
    idxs = [i for i, l in enumerate(lines) if l == t]
    assert len(idxs) == 1, (t, idxs)
    i = idxs[0]
    indent = "                "
    if "this.transProtocolCombo" in t:
        pre = indent + "vpsInfoPane.getChildren().remove(this.transProtocolCombo);"
    else:
        pre = indent + "vpsInfoPane.getChildren().remove(passText);"
    lines.insert(i, pre)

io.open(P, "w", encoding="utf-8", newline="").write("\n".join(lines))
print("follow-up patch OK, lines:", len(lines))
