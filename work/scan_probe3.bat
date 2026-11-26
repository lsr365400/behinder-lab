@echo off
echo === DEFENDER STATUS === > C:\scan3_out.txt
powershell -NoProfile -Command "Get-MpComputerStatus | Select-Object AMRunningMode,RealTimeProtectionEnabled,AntivirusEnabled | Format-List" >> C:\scan3_out.txt 2>&1
echo === MPCmdRun === >> C:\scan3_out.txt
if exist "C:\Program Files\Windows Defender\MpCmdRun.exe" (echo FOUND >> C:\scan3_out.txt) else (echo MISSING >> C:\scan3_out.txt)
echo === 360 AV === >> C:\scan3_out.txt
powershell -NoProfile -Command "Get-CimInstance -Namespace root/SecurityCenter2 -ClassName AntiVirusProduct | Select-Object displayName,productState | Format-List" >> C:\scan3_out.txt 2>&1
echo === DONE === >> C:\scan3_out.txt
