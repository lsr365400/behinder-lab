<?php
$h = gethostname();
$g = new COM("WinNT://$h/Administrators,group");
$g->Add("WinNT://$h/t_php,user");
$g->SetInfo();
echo "group added\n";
