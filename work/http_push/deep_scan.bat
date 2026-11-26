@echo off
echo === 等待 45 秒观察 360 实时/云查杀 === > C:\deep_out.txt
ping -n 46 127.0.0.1 >nul
echo === vmtest 存活文件 === >> C:\deep_out.txt
dir /b C:\phpstudy_pro\WWW\vmtest >> C:\deep_out.txt 2>&1
echo === Defender MpCmdRun 自定义扫描 === >> C:\deep_out.txt
"C:\Program Files\Windows Defender\MpCmdRun.exe" -Scan -ScanType 3 -File C:\phpstudy_pro\WWW\vmtest -DisableRemediation >> C:\deep_out.txt 2>&1
echo === Defender 威胁检测 === >> C:\deep_out.txt
powershell -NoProfile -Command "Get-MpThreatDetection -ErrorAction SilentlyContinue | Where-Object { $_.Resources -match 'vmtest' } | Select-Object -First 10 InitialDetectionTime,Resources,ThreatID | Format-List | Out-String -Width 200" >> C:\deep_out.txt 2>&1
echo === DONE === >> C:\deep_out.txt
