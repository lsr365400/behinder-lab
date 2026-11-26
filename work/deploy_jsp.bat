@echo off
if not exist C:\jre8.zip exit /b 1
if exist C:\jre8x rd /s /q C:\jre8x
powershell -NoProfile -Command "Expand-Archive C:\jre8.zip C:\jre8x -Force"
for /d %%d in (C:\jre8x\*) do move "%%d" C:\jre8 >nul 2>&1
if exist C:\tomcat9x rd /s /q C:\tomcat9x
powershell -NoProfile -Command "Expand-Archive C:\tomcat9.zip C:\tomcat9x -Force"
for /d %%d in (C:\tomcat9x\*) do move "%%d" C:\tomcat9 >nul 2>&1
mkdir C:\tomcat9\webapps\ROOT\WEB-INF\lib
copy /y C:\t9s\jna.jar C:\tomcat9\webapps\ROOT\WEB-INF\lib\ >nul 2>&1
copy /y C:\t9s\jna-platform.jar C:\tomcat9\webapps\ROOT\WEB-INF\lib\ >nul 2>&1
copy /y C:\t9s\sample11_refl.jsp C:\tomcat9\webapps\ROOT\ >nul 2>&1
copy /y C:\t9s\sample5.jsp C:\tomcat9\webapps\ROOT\ >nul 2>&1
copy /y C:\t9s\sample6.jsp C:\tomcat9\webapps\ROOT\ >nul 2>&1
copy /y C:\t9s\sample7.jsp C:\tomcat9\webapps\ROOT\ >nul 2>&1
netsh advfirewall firewall add rule name="Tomcat8080" dir=in action=allow protocol=TCP localport=8080 >nul 2>&1
dir /b C:\tomcat9\webapps\ROOT\sample*.jsp > C:\deploy_out.txt 2>&1
if exist C:\jre8\bin\java.exe (echo JRE-OK >> C:\deploy_out.txt) else (echo JRE-MISSING >> C:\deploy_out.txt)
