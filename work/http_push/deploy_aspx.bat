@echo off
mkdir C:\inetpub\wwwroot\vmtest >nul 2>&1
copy /y C:\t9s\sample8_aspx_default.aspx C:\inetpub\wwwroot\vmtest\s8.aspx >nul 2>&1
copy /y C:\t9s\sample9_aspx_char_reflect.aspx C:\inetpub\wwwroot\vmtest\s9.aspx >nul 2>&1
echo === DEPLOYED === > C:\aspx_deploy.txt 2>&1
dir /b C:\inetpub\wwwroot\vmtest >> C:\aspx_deploy.txt 2>&1
netsh advfirewall firewall add rule name="IIS80" dir=in action=allow protocol=TCP localport=80 >> C:\aspx_deploy.txt 2>&1
echo === FILES IN ROOT === >> C:\aspx_deploy.txt 2>&1
dir /b C:\inetpub\wwwroot >> C:\aspx_deploy.txt 2>&1
echo === IIS STATUS === >> C:\aspx_deploy.txt 2>&1
net start | findstr /i "W3SVC" >> C:\aspx_deploy.txt 2>&1
echo === DONE === >> C:\aspx_deploy.txt 2>&1
