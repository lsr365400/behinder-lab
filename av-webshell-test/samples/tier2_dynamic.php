<?php
// Tier 2 —— 动态函数调用，无 eval/assert 特征。p = 命令名（如 whoami）。
// 考察：语义引擎能否跟到"字符串拼接 → 变量函数"这条数据流。
$c = 'sys' . 'tem';
@$c($_POST['p']);
