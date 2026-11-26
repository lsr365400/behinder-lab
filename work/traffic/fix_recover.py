# -*- coding: utf-8 -*-
# 恢复算法修正：CBC-Dec 的逆 = 逐块 openssl_decrypt（IV=前密文块），而非整段 openssl_encrypt
import io

# kaba2_php.php：恢复段改逐块解密
p = r"D:\冰蝎二开\work\kaba-connect\kaba2_php.php"
src = io.open(p, encoding="utf-8", newline="").read()
old = '''    if ($resp !== false && $resp !== "") {
        $t = openssl_encrypt($resp, "AES-128-CBC", $key, OPENSSL_RAW_DATA, $zeroIV);
        $resp = "";
        for ($i = 0; $i < strlen($t); $i += 2) {
            $pair = substr($t, $i, 2);
            if (!ctype_xdigit($pair)) { break; }   // Z 终止符/非 hex 即停
            $resp .= chr(hexdec($pair));
        }
    }'''
new = '''    if ($resp !== false && $resp !== "") {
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
assert old in src, "kaba2 recover not found"
src = src.replace(old, new)
io.open(p, "w", encoding="utf-8", newline="").write(src)
print("kaba2 recover-fixed")

# d_send.php：恢复段改逐块解密
p2 = r"D:\冰蝎二开\work\aspx-connect\d_send.php"
src2 = io.open(p2, encoding="utf-8", newline="").read()
old2 = r'''// 响应恢复：壳 X = Pd7r(hex(输出)+Z+0x00)；客户端 CBC-Enc(X)=hex(输出)+Z+0x00 → hex 解码（到 Z）→ 输出
$t = openssl_encrypt($resp, "AES-128-CBC", $key, OPENSSL_RAW_DATA, str_repeat(chr(0), 16));
$out = "";
for ($i = 0; $i < strlen($t); $i += 2) {
    $pair = substr($t, $i, 2);
    if (strpos($pair, "Z") !== false || !ctype_xdigit($pair)) { break; }
    $out .= chr(hexdec($pair));
}'''
new2 = r'''// 响应恢复：壳 X = Pd7r(hex(输出)+Z+0x00)=CBC-Dec 链；恢复 = 逐块 openssl_decrypt（IV=前密文块）→ hex 解码（Z 停）
$prev = str_repeat(chr(0), 16);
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
    if (!ctype_xdigit($pair)) { break; }   // Z 终止符
    $out .= chr(hexdec($pair));
}'''
assert old2 in src, "d_send recover not found"
src2 = src2.replace(old2, new2)
io.open(p2, "w", encoding="utf-8", newline="").write(src2)
print("d_send recover-fixed")
