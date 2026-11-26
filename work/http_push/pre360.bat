@echo off
powershell -NoProfile -Command "Get-CimInstance -Namespace root/SecurityCenter2 -ClassName AntiVirusProduct | Select-Object displayName,productState | Format-List" > C:\pre360.txt 2>&1
echo === IIS STATUS === >> C:\pre360.txt 2>&1
powershell -NoProfile -Command "Get-WindowsOptionalFeature -Online -FeatureName IIS-WebServerRole -ErrorAction SilentlyContinue | Select-Object FeatureName,State | Format-List" >> C:\pre360.txt 2>&1
echo === WWWROOT === >> C:\pre360.txt 2>&1
if exist C:\inetpub\wwwroot (dir /b C:\inetpub\wwwroot >> C:\pre360.txt 2>&1) else (echo MISSING >> C:\pre360.txt 2>&1)
echo === DONE === >> C:\pre360.txt 2>&1
