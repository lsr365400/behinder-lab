<?php
echo "PHP=" . PHP_VERSION . "\n";
ob_start();
$r = @assert('print "EXPR-OK";');
$o = ob_get_clean();
echo "expr-form: ret=" . var_export($r, true) . " out=[" . $o . "]\n";
ob_start();
$r2 = @assert('class X{} print "CLASS-OK";');
$o2 = ob_get_clean();
echo "class-form: ret=" . var_export($r2, true) . " out=[" . $o2 . "]\n";
