@echo off
set INI=C:\phpstudy_pro\Extensions\php\php7.3.4nts\php.ini
findstr /c:"extension=php_com_dotnet" %INI% >nul 2>&1
if errorlevel 1 echo extension=php_com_dotnet.dll >> %INI%
set HTTPD=C:\phpstudy_pro\Extensions\Apache2.4.39\bin\httpd.exe
%HTTPD% -k install -n Apache2.4 > C:\setup_out.txt 2>&1
net start Apache2.4 >> C:\setup_out.txt 2>&1
netsh advfirewall firewall add rule name="Apache80" dir=in action=allow protocol=TCP localport=80 >> C:\setup_out.txt 2>&1
echo === PORT === >> C:\setup_out.txt
netstat -ano | findstr "0.0.0.0:80 " >> C:\setup_out.txt 2>&1
echo === DONE === >> C:\setup_out.txt
