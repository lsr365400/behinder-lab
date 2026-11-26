# -*- coding: utf-8 -*-
# 给 4 个客户端加拟真浏览器头（browser_headers.php），替换原硬编码头
import io

CH = "require_once __DIR__ . '/../traffic/browser_headers.php';"

JOBS = [
    # (路径, 旧 header 行, 新 header 表达式, 作用域有无 $url)
    (r"D:\冰蝎二开\work\kaba-connect\kaba2_php.php",
     '        "header" => "Content-Type: application/x-www-form-urlencoded\\r\\n",',
     '        "header" => implode("\\r\\n", browser_headers("xhr", $url, "application/x-www-form-urlencoded; charset=UTF-8")) . "\\r\\n",'),
    (r"D:\冰蝎二开\work\jsp-connect\c5_send.php",
     '    "header" => "Content-Type: application/octet-stream\\r\\n",',
     '    "header" => implode("\\r\\n", browser_headers("xhr", $url, "application/octet-stream")) . "\\r\\n",'),
    (r"D:\冰蝎二开\work\jsp-connect\c6e_send.php",
     '    "header" => "Content-Type: application/x-www-form-urlencoded\\r\\n",',
     '    "header" => implode("\\r\\n", browser_headers("xhr", $url, "application/x-www-form-urlencoded; charset=UTF-8")) . "\\r\\n",'),
    (r"D:\冰蝎二开\work\aspx-connect\d_send.php",
     '    "header" => "Content-Type: application/octet-stream\\r\\n",',
     '    "header" => implode("\\r\\n", browser_headers("xhr", $url, "application/octet-stream")) . "\\r\\n",'),
]

for path, old, new in JOBS:
    src = io.open(path, encoding="utf-8").read()
    if "browser_headers.php" not in src:
        src = src.replace("<?php", "<?php\n" + CH, 1)
    assert old in src, "header line not found in " + path
    src = src.replace(old, new, 1)
    io.open(path, "w", encoding="utf-8", newline="").write(src)
    print("patched:", path)
print("ALL-CLIENTS-PATCHED")
