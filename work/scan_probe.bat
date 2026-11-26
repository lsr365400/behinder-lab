@echo off
echo === HOST === > C:\scan_out.txt
hostname >> C:\scan_out.txt 2>&1
echo === 360 EXES === >> C:\scan_out.txt
if exist "C:\Program Files (x86)\360\360safe\360Safe.exe" (echo 360Safe.exe FOUND >> C:\scan_out.txt) else (echo 360Safe.exe MISSING >> C:\scan_out.txt)
dir /b "C:\Program Files (x86)\360\360safe\*.exe" >> C:\scan_out.txt 2>&1 | findstr /I "scan 360" 
echo === SAMPLE DIR === >> C:\scan_out.txt
if exist C:\phpstudy_pro\WWW\vmtest (dir /b C:\phpstudy_pro\WWW\vmtest >> C:\scan_out.txt 2>&1) else (echo vmtest MISSING >> C:\scan_out.txt)
echo === TOMCAT DIR === >> C:\scan_out.txt
if exist C:\tomcat9\webapps\ROOT (dir /b C:\tomcat9\webapps\ROOT\*.jsp >> C:\scan_out.txt 2>&1) else (echo tomcat MISSING >> C:\scan_out.txt)
echo === DONE === >> C:\scan_out.txt
