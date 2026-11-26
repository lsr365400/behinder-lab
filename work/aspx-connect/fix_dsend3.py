# -*- coding: utf-8 -*-
# d_send.php 恢复段补丁 v2（实际块为单行 \n 格式）
import io
p = r"D:\冰蝎二开\work\aspx-connect\d_send.php"
src = io.open(p, encoding="utf-8", newline="").read()
old = r"""$t = openssl_encrypt($resp, "AES-128-CBC", $key, OPENSSL_RAW_DATA, str_repeat(chr(0), 16));
$out = "";
for ($i = 0; $i < strlen($t); $i += 2) {
    $pair = substr($t, $i, 2);
    if (strpos($pair, "Z") !== false || !ctype_xdigit($pair)) { bre"""
new = r"""$prev = str_repeat(chr(0), 16);
$hx = "";
for ($i = 0; $i < strlen($resp); $i += 16) {
    $blk = substr($resp, $i, 16);
    $dec = openssl_decrypt($blk, "AES-128-CBC", $key, OPENSSL_RAW_DATA, $prev);
    if ($dec === false) { break; }
    $hx .= $dec;
    $prev = $blk;
}
$out = "";
for ($i = 0; $i < strlen($hx); $i += 2) {
    $pair = substr($hx, $i, 2);
    if (!ctype_xdigit($pair)) { break; }
    $out .= chr(hexdec($pair));
}
if (true) { $pair = "contin"""
assert old in src, "old v2 not found"
src = src.replace(old, new)
io.open(p, "w", encoding="utf-8", newline="").write(src)
print("d_send recover-fixed v2")
