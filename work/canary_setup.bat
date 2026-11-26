@echo off
mkdir C:\t9s 2>nul
echo canary > C:\t9s\canary_tools.txt
powershell -NoProfile -Command "Get-MpComputerStatus | Select-Object AMRunningMode,RealTimeProtectionEnabled,AntivirusSignatureLastUpdated | Out-File C:\t9s\defstatus.txt -Encoding utf8"
powershell -NoProfile -Command "Get-MpThreatDetection -ErrorAction SilentlyContinue | Sort-Object InitialDetectionTime -Descending | Select-Object -First 8 InitialDetectionTime,Resources,ThreatID | Out-File C:\t9s\threats.txt -Encoding utf8"
dir /b C:\t9s > C:\probe1.txt 2>&1
