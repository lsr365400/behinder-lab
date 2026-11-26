# -*- coding: utf-8 -*-
# 补丁剩余 3 客户端（kaba2 已完成）；已带 browser_headers 的自动跳过
CH = "require_once __DIR__ . '/../traffic/browser_headers.php';"
JOBS = [
    (r"D:\冰蝎二开\work\jsp-connect\c5_send.php",
     '    "header" => "Content-Type: application/x-www-form-urlencoded\\r\\n",',
     '    "header" => implode("\\r\\n", browser_headers("xhr", $url, "application/x-www-form-urlencoded; charset=UTF-8")) . "\\r\\n",'),
    (r"D:\冰蝎二开\work\jsp-connect\c6e_send.php",
     '    "header" => "Content-Type: application/x-www-form-urlencoded\\r\\n",',
     '    "header" => implode("\\r\\n", browser_headers("xhr", $url, "application/x-www-form-urlencoded; charset=UTF-8")) . "\\r\\n",'),
    (r"D:\冰蝎二开\work\aspx-connect\d_send.php",
     '    "header" => "Content-Type: application/octet-stream\\r\\n",',
     '    "header" => implode("\\r\\n", browser_headers("xhr", $url, "application/octet-stream")) . "\\r\\n",'),
]
for path, old, new in JOBS:
    src = open(path, encoding="utf-8").read()
    if "browser_headers.php" in src:
        print("skip(已带):", path); continue
    assert old in src, "not found: " + path
    src = src.replace("<?php", "<?php\n" + CH, 1).replace(old, new, 1)
    open(path, "w", encoding="utf-8", newline="").write(src)
    print("patched:", path)
print("DONE")
