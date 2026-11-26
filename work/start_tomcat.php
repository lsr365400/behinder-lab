<?php
if (!isset($_GET['go'])) { echo 'ready'; exit; }
$cmd = 'start /B "tomcat" "C:\jre8b\bin\java.exe" -Dcatalina.base=C:\tomcat9 -Dcatalina.home=C:\tomcat9 -Djava.io.tmpdir=C:\tomcat9\temp -classpath "C:\tomcat9\bin\bootstrap.jar;C:\tomcat9\bin\tomcat-juli.jar" org.apache.catalina.startup.Bootstrap start 1>C:\vmtest_stage\tc.log 2>&1';
pclose(popen('cmd /c ' . $cmd, 'r'));
echo 'spawned';
