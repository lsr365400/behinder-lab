# -*- coding: utf-8 -*-
# d_send 响应恢复 IV 修正：壳 Pd7r 用零 IV，客户端恢复也必须零 IV
import io
p = r"D:\冰蝎二开\work\aspx-connect\d_send.php"
src = io.open(p, encoding="utf-8", newline="").read()
old = '$t = openssl_encrypt($resp, "AES-128-CBC", $key, OPENSSL_RAW_DATA, $key);'
new = '$t = openssl_encrypt($resp, "AES-128-CBC", $key, OPENSSL_RAW_DATA, str_repeat(chr(0), 16));'
assert old in src, "not found"
src = src.replace(old, new)
io.open(p, "w", encoding="utf-8", newline="").write(src)
print("IV fixed")
