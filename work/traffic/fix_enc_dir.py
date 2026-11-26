# -*- coding: utf-8 -*-
# 恢复方向修正：openssl_encrypt 整段（CBC-Enc∘CBC-Dec=id），替换误用的逐块 decrypt
import io

# d_send.php：整段 Enc + hex 解码（Z 停）
p = r"D:\冰蝎二开\work\aspx-connect\d_send.php"
src = io.open(p, encoding="utf-8", newline="").read()
old = r'''// 响应恢复：壳 X = Pd7r(hex(输出)+Z+0x00)=CBC-Dec 链；恢复 = 逐块 openssl_decrypt（IV=前密文块，首块 IV=零）→ hex(输出)+Z → hex 解码（Z 停）
$prev = str_repeat(chr(0), 16);
$hx = "";
for ($i = 0; $i < strlen($resp); $i += 16) {
    $blk = substr($resp, $i, 16);
    $dec = openssl_decrypt($blk, "AES-128-CBC", $key, OPENSSL_RAW_DATA | OPENSSL_ZERO_PADDING, $prev);
    if ($dec === false) { break; }
    $hx .= $dec;
    $prev = $blk;
}
$out = "";
for ($i = 0; $i < strlen($hx); $i += 2) {
    $pair = substr($hx, $i, 2);
    if (!ctype_xdigit($pair)) { break; }   // Z 终止符
    $out .= chr(hexdec($pair));
}'''
new = r'''// 响应恢复：壳 X = Pd7r(hex(输出)+Z+0x00 填充)=CBC-Dec；客户端 CBC-Enc(X)=t（Enc∘Dec=id，Enc 链=X 块）
// → t = hex(输出)+Z+0x00 → hex 解码（Z 停）→ 输出
$t = openssl_encrypt($resp, "AES-128-CBC", $key, OPENSSL_RAW_DATA, str_repeat(chr(0), 16));
$out = "";
for ($i = 0; $i < strlen($t); $i += 2) {
    $pair = substr($t, $i, 2);
    if (!ctype_xdigit($pair)) { break; }   // Z 终止符
    $out .= chr(hexdec($pair));
}'''
assert old in src, "d_send old not found"
src = src.replace(old, new)
io.open(p, "w", encoding="utf-8", newline="").write(src)
print("d_send enc-fixed")

# kaba2_php.php：整段 Enc + base64_decode
p2 = r"D:\冰蝎二开\work\kaba-connect\kaba2_php.php"
src2 = io.open(p2, encoding="utf-8", newline="").read()
old2 = r'''    if ($resp !== false && $resp !== "") {
        // 壳 X = pd7r(hex(输出)+Z+0x00填充)=CBC-Dec 链；恢复 = 逐块 openssl_decrypt（IV=前密文块）→ hex 解码（Z 停）
        $prev = str_repeat(chr(0), 16);
        $hx = "";
        for ($i = 0; $i < strlen($resp); $i += 16) {
            $blk = substr($resp, $i, 16);
            $dec = openssl_decrypt($blk, "AES-128-CBC", $key, OPENSSL_RAW_DATA, $prev);
            if ($dec === false) { break; }
            $hx .= $dec;
            $prev = $blk;
        }
        $resp = "";
        for ($i = 0; $i < strlen($hx); $i += 2) {
            $pair = substr($hx, $i, 2);
            if (!ctype_xdigit($pair)) { break; }   // Z 终止符
            $resp .= chr(hexdec($pair));
        }
    }'''
new2 = r'''    if ($resp !== false && $resp !== "") {
        // 壳 X = pd7(cb64e(输出)+0x00 填充)=CBC-Dec；客户端 CBC-Enc(X)=t（Enc∘Dec=id，Enc 链=X 块）
        // → t = cb64e(输出)+0x00 → base64_decode → 输出
        $t = openssl_encrypt($resp, "AES-128-CBC", $key, OPENSSL_RAW_DATA, $zeroIV);
        $resp = base64_decode($t);
    }'''
assert old2 in src2, "kaba2 old not found"
src2 = src2.replace(old2, new2)
io.open(p2, "w", encoding="utf-8", newline="").write(src2)
print("kaba2 enc-fixed")
