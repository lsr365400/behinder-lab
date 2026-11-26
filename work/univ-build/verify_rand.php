<?php
$key = substr(md5("rebeyond"), 0, 16);
$ziv = str_repeat(chr(0), 16);
function rand_fnname() {
    $base = "create_function"; $out = "";
    for ($i = 0; $i < strlen($base); $i++) { $c = $base[$i]; $out .= mt_rand(0,1) ? strtoupper($c) : $c; }
    return $out;
}
function rand_comment() {
    $al = "abcdefghijklmnopqrstuvwxyz0123456789"; $n = 4 + mt_rand(0,8); $s = "";
    for ($i=0;$i<$n;$i++){ $s .= $al[mt_rand(0, strlen($al)-1)]; }
    return "/*".$s."*/";
}
function makeBody($code) {
    global $key, $ziv;
    $plain = rand_fnname()."|".rand_comment().$code;
    return "d=".urlencode(base64_encode(openssl_encrypt($plain, "AES-128-CBC", $key, OPENSSL_RAW_DATA, $ziv)));
}
$code = "echo 'PONGKABA2OK';";
$a = makeBody($code); $b = makeBody($code);
echo "A-head27: ".substr($a,0,27)."\n";
echo "B-head27: ".substr($b,0,27)."\n";
echo "A-len: ".strlen($a)."  B-len: ".strlen($b)."\n";
echo "A-md5: ".md5($a)."\n";
echo "B-md5: ".md5($b)."\n";
echo ($a !== $b && substr($a,0,27) !== substr($b,0,27)) ? "[PASS] 首块/body 已随机化\n" : "[FAIL] 仍可复现\n";
