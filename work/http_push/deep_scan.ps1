$out = @()
$out += '=== vmtest files (after 360 realtime/cloud) ==='
$f = Get-ChildItem 'C:\phpstudy_pro\WWW\vmtest' -ErrorAction SilentlyContinue
if ($f) { $f | ForEach-Object { $out += ($_.Name + ' ' + $_.Length + 'B') } } else { $out += '(EMPTY)' }
$out += '=== Defender status ==='
try { $s = Get-MpComputerStatus -ErrorAction Stop; $out += ('AMRunningMode=' + $s.AMRunningMode + ' RTP=' + $s.RealTimeProtectionEnabled) } catch { $out += ('MpStatus-ERR: ' + $_.Exception.Message) }
$out += '=== Defender MpCmdRun custom scan ==='
$mp = 'C:\Program Files\Windows Defender\MpCmdRun.exe'
if (Test-Path $mp) { $r = & $mp -Scan -ScanType 3 -File 'C:\phpstudy_pro\WWW\vmtest' -DisableRemediation 2>&1; $out += ($r | Out-String).Trim() } else { $out += 'MpCmdRun-NOT-FOUND' }
$out += '=== Defender threat detections (vmtest) ==='
try {
    $t = Get-MpThreatDetection -ErrorAction Stop | Where-Object { $_.Resources -match 'vmtest' }
    if ($t) { foreach ($x in $t) { $out += ('TIME=' + $x.InitialDetectionTime + ' RES=' + ($x.Resources -join ',') + ' ID=' + $x.ThreatID) } } else { $out += 'NO-DETECTION' }
} catch { $out += ('ThreatQuery-ERR: ' + $_.Exception.Message) }
$out | Out-File 'C:\deep_result.txt' -Encoding utf8
