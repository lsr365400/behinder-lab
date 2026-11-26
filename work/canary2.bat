@echo off
if not exist C:\t9s mkdir C:\t9s
echo canary > C:\t9s\canary_tools.txt
dir /b C:\t9s > C:\probe1.txt 2>&1
powershell -NoProfile -Command "Get-MpComputerStatus | Select-Object AMRunningMode,RealTimeProtectionEnabled | Out-File C:\t9s\defstatus.txt -Encoding utf8"
dir /b C:\t9s > C:\probe2.txt 2>&1
