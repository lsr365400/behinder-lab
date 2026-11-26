$p80 = Get-NetTCPConnection -LocalPort 80 -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
if ($p80) { "80OWNER=" + (Get-Process -Id $p80.OwningProcess -ErrorAction SilentlyContinue).ProcessName }
C:\Windows\System32\inetsrv\appcmd.exe set site "Default Web Site" /bindings:http/*:8086: | Out-Null
C:\Windows\System32\inetsrv\appcmd.exe start site "Default Web Site" | Out-Null
Start-Sleep 2
$st = (Get-Website -Name "Default Web Site" -ErrorAction SilentlyContinue).state
"SITESTATE=" + $st
"PORT8086=" + ((Get-NetTCPConnection -LocalPort 8086 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count)
$fw = Get-NetFirewallRule -DisplayName "IIS8086" -ErrorAction SilentlyContinue
if (-not $fw) { New-NetFirewallRule -DisplayName "IIS8086" -Direction Inbound -Protocol TCP -LocalPort 8086 -Action Allow -ErrorAction SilentlyContinue | Out-Null; "FW-CREATED" } else { "FW-EXISTS" }
