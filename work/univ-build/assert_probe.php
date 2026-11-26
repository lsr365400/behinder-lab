<?php
echo "PHP=" . PHP_VERSION . "\n";
echo "assert.active=" . var_export(ini_get('assert.active'), true) . "\n";
echo "assert.bail=" . var_export(ini_get('assert.bail'), true) . "\n";
echo "assert.exception=" . var_export(ini_get('assert.exception'), true) . "\n";
echo "zend.assertions=" . var_export(ini_get('zend.assertions'), true) . "\n";
ob_start();
$r = @assert('echo "ASSERT-EXEC-OK";');
$o = ob_get_clean();
echo "return=" . var_export($r, true) . " out=[" . $o . "]\n";
