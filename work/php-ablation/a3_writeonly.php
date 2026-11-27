<?php
$tf=sys_get_temp_dir().DIRECTORY_SEPARATOR.'x'.substr(md5('k'.mt_rand()),0,8).'.tmp';
file_put_contents($tf,'<?php echo 1;');
include $tf;
@file_put_contents($tf,'');
