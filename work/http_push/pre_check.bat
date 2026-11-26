@echo off
powershell -NoProfile -ExecutionPolicy Bypass -Command "Get-CimInstance -Namespace root/SecurityCenter2 -ClassName AntiVirusProduct | Select-Object displayName,productState | Format-List" > C:\pre_out.txt 2>&1
echo === APACHE === >> C:\pre_out.txt
tasklist /fi "imagename eq httpd.exe" >> C:\pre_out.txt 2>&1
echo === PORT 80 === >> C:\pre_out.txt
netstat -ano | findstr ":80 " >> C:\pre_out.txt 2>&1
echo === VMTEST FILES === >> C:\pre_out.txt
dir /b C:\phpstudy_pro\WWW\vmtest >> C:\pre_out.txt 2>&1
echo === PHP INI COM === >> C:\pre_out.txt
findstr /c:"extension=php_com_dotnet" C:\phpstudy_pro\Extensions\php\php7.3.4nts\php.ini >> C:\pre_out.txt 2>&1
echo === DONE === >> C:\pre_out.txt
