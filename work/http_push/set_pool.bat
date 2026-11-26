@echo off
C:\Windows\System32\inetsrv\appcmd set apppool /apppool.name:DefaultAppPool /processModel.identityType:LocalSystem > C:\pool_out.txt 2>&1
net stop W3SVC >> C:\pool_out.txt 2>&1
net start W3SVC >> C:\pool_out.txt 2>&1
echo === POOL === >> C:\pool_out.txt 2>&1
C:\Windows\System32\inetsrv\appcmd list apppool DefaultAppPool /text:processModel.identityType >> C:\pool_out.txt 2>&1
echo === DONE === >> C:\pool_out.txt 2>&1
