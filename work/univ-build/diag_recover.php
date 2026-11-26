<?php
// 用 Diag2 抓到的响应在 PHP 侧复跑四步恢复，验证恢复算法本身
$resp = "b44661dd6bd4674702859bdf89fa9607cb06ec8d31bd7712b456a56e868b896b";
$key = "e45e329feb5d925b";
$ziv = str_repeat(chr(0), 16);
// ① hex 解码
$X = pack("H*", $resp);
var_dump(strlen($X));
// ② CBC-Enc NoPadding
$tp = openssl_encrypt($X, "AES-128-CBC", $key, OPENSSL_RAW_DATA | OPENSSL_ZERO_PADDING, $ziv);
var_dump(bin2hex($tp));
// ③ hex 解码（Z 停）
$hx = "";
for ($i = 0; $i < strlen($tp); $i += 2) {
    $pair = substr($tp, $i, 2);
    if (!ctype_xdigit($pair)) { break; }
    $hx .= $pair;
}
var_dump($hx);
// ④
var_export(pack("H*", $hx));
echo "\n";
