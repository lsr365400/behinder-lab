# -*- coding: utf-8 -*-
"""删除模板文件头的固定版本标记注释行（无功能价值，随机化也不如直接去掉）。"""
import re

FILES = [
    r"D:/冰蝎二开/work/univ-build/freekill/php_univ7.php",
    r"D:/冰蝎二开/work/univ-build/freekill/php_univ8.php",
]

for f in FILES:
    t = open(f, encoding="utf-8").read()
    t2 = re.sub(r"/\* [0-9a-f]{16} build [0-9a-f]{8} \*/\n", "", t, count=1)
    assert t2 != t, "marker comment not found: " + f
    assert "build " not in t2.split("@error_reporting")[0], "residual build marker: " + f
    open(f, "w", encoding="utf-8", newline="\n").write(t2)
    print("CLEANED", f, len(t2.encode("utf-8")), "bytes (was", len(t.encode("utf-8")), ")")
