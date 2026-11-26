Get-NetConnectionProfile -ErrorAction SilentlyContinue | ForEach-Object { "PROFILE=" + $_.InterfaceAlias + " Cat=" + $_.NetworkCategory }
$pf = Get-NetFirewallProfile -ErrorAction SilentlyContinue
foreach ($p in $pf) { "FW=" + $p.Name + " Enabled=" + $p.Enabled + " Inbound=" + $p.DefaultInboundAction + " Outbound=" + $p.DefaultOutboundAction }
"L80=" + ((Get-NetTCPConnection -LocalPort 80 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count)
"L8080=" + ((Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count)
"L8085=" + ((Get-NetTCPConnection -LocalPort 8085 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count)
"360PROC=" + ((Get-Process | Where-Object { $_.ProcessName -like "360*" -or $_.ProcessName -like "ZhuDong*" } | ForEach-Object { $_.ProcessName }) -join ",")
