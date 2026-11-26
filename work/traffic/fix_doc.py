# -*- coding: utf-8 -*-
p = r"D:\冰蝎二开\免杀记录\流量层\流量层检测流水线.md"
src = open(p, encoding="utf-8").read()
bs = chr(92)
good = "work" + bs + "traffic" + bs + "browser_headers.php"
bad = "work" + "\t" + "raffic" + bs + "browser_headers.php"
src = src.replace(bad, good)
open(p, "w", encoding="utf-8").write(src)
print("fixed:", good in open(p, encoding="utf-8").read())
