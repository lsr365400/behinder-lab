
"APACHE=" + (Get-Service Apache2.4 -ErrorAction SilentlyContinue).Status
"W3SVC=" + (Get-Service W3SVC -ErrorAction SilentlyContinue).Status
"80OWNER=" + ((Get-NetTCPConnection -LocalPort 80 -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1).OwningProcess)
$p80=(Get-NetTCPConnection -LocalPort 80 -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1).OwningProcess
if ($p80) { "80NAME=" + (Get-Process -Id $p80 -ErrorAction SilentlyContinue).ProcessName }
"WWWDIR=" + (Test-Path C:\phpstudy_pro\WWWmtest)
