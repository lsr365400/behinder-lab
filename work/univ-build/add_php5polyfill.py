# -*- coding: utf-8 -*-
"""给两版 PHP 壳模板加 random_bytes 降级：PHP 5.3~5.6 无 random_bytes（7.0 引入），
用 mt_rand 填充替代；PHP 7/8 上 function_exists 为真，走原生，行为不变。"""
import os

FILES = [
    r"D:/冰蝎二开/work/univ-build/freekill/php_univ7.php",
    r"D:/冰蝎二开/work/univ-build/freekill/php_univ8.php",
]
POLY = ("if(!function_exists('random_bytes')){function random_bytes($n){$s='';"
        "for($i=0;$i<$n;$i++){$s.=chr(mt_rand(0,255));}return $s;}}\n")
MARK = "@error_reporting(0);"

for f in FILES:
    t = open(f, encoding="utf-8").read()
    assert "function random_bytes($n)" not in t, "already patched: " + f
    assert MARK in t, "marker missing: " + f
    t = t.replace(MARK, POLY + MARK, 1)
    open(f, "w", encoding="utf-8", newline="\n").write(t)
    print("PATCHED", f, len(t.encode("utf-8")), "bytes")
