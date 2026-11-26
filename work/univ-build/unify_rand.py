# -*- coding: utf-8 -*-
"""统一随机源（幂等）：删 random_bytes polyfill，换成壳内 rb8（chr(mt_rand) 填充，PHP 4~8 全兼容）。
   注意：v7 模板的 function_exists($fn9t) 是执行器判断，必须保留。"""
FILES = [
    r"D:/冰蝎二开/work/univ-build/freekill/php_univ7.php",
    r"D:/冰蝎二开/work/univ-build/freekill/php_univ8.php",
]
POLY = ("if(!function_exists('random_bytes')){function random_bytes($n){$s='';"
        "for($i=0;$i<$n;$i++){$s.=chr(mt_rand(0,255));}return $s;}}\n")
DEF = "function rb8($n){$s='';for($i=0;$i<$n;$i++){$s.=chr(mt_rand(0,255));}return $s;}\n"

for f in FILES:
    t = open(f, encoding="utf-8").read()
    if POLY in t:
        t = t.replace(POLY, DEF, 1)
    n = t.count("random_bytes(")
    if n:
        t = t.replace("random_bytes(", "rb8(")
    assert "random_bytes" not in t, "residual random_bytes: " + f
    assert "function rb8($n)" in t, "rb8 def missing: " + f
    open(f, "w", encoding="utf-8", newline="\n").write(t)
    print("OK", f, len(t.encode("utf-8")), "bytes, call sites:", n)
