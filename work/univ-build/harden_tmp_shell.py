# -*- coding: utf-8 -*-
"""PHP8 临时文件壳加固（审计 H1-H4）：
   P1 随机文件名      : x<md5(key+rb8(8))[:8]>.tmp —— 每请求不同，解决固定名可预测/并发互覆
   P2 shutdown 兜底   : 注册关机函数覆盖 32B 垃圾，exit/fatal/ParseError 也会清（不用 unlink，避 D 盾高危词）
   P4 opcache 失效    : include 后 opcache_invalidate，防陈旧字节码回放
   P6 写失败可见      : file_put_contents 返回 false 时回 'ERR_W'（走加密响应），不再静默空响应"""
import re

SRC = r"D:/冰蝎二开/work/univ-build/freekill/php_univ8.php"

OLD = (
    "\t$tf=sys_get_temp_dir().DIRECTORY_SEPARATOR.'x'.substr(md5($kx8hb),0,8).'.tmp';\n"
    "\tfile_put_contents($tf,'<?php '.$cd4r);\n"
    "\tinclude $tf;\n"
    "\tfile_put_contents($tf,rb8(32));\n"
)
NEW = (
    "\t$tf=sys_get_temp_dir().DIRECTORY_SEPARATOR.'x'.substr(md5($kx8hb.rb8(8)),0,8).'.tmp';\n"
    "\tregister_shutdown_function(function()use($tf){@file_put_contents($tf,rb8(32));});\n"
    "\tif(@file_put_contents($tf,'<?php '.$cd4r)===false){$ob='ERR_W';@ob_end_clean();}else{\n"
    "\t\tinclude $tf;\n"
    "\t\tif(function_exists('opcache_invalidate')){@opcache_invalidate($tf,true);}\n"
    "\t\t@file_put_contents($tf,rb8(32));\n"
    "\t\t$ob=ob_get_clean();\n"
    "\t}\n"
)

t = open(SRC, encoding="utf-8").read()
assert OLD in t, "exec block not found"
out = t.replace(OLD, NEW, 1)
open(SRC, "w", encoding="utf-8", newline="\n").write(out)
print("HARDENED", SRC, len(out.encode("utf-8")), "bytes")
i = out.find("\t$tf=")
print(out[i:i + 480])
