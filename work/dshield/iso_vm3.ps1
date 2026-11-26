try {
  Get-NetRoute -DestinationPrefix 0.0.0.0/0 -ErrorAction SilentlyContinue | Remove-NetRoute -Confirm:$false -ErrorAction SilentlyContinue
  Start-Sleep 2
  "GW-AFTER-PS=" + ((Get-NetRoute -DestinationPrefix 0.0.0.0/0 -ErrorAction SilentlyContinue | Measure-Object).Count)
} catch { "PS-EXC=" + $_.Exception.Message }
$gw = (Get-NetRoute -DestinationPrefix 0.0.0.0/0 -ErrorAction SilentlyContinue | Measure-Object).Count
if ($gw -gt 0) {
  "FALLBACK-FIREWALL"
  $lan = Get-NetFirewallRule -DisplayName "ISOL-ALLOW-LAN" -ErrorAction SilentlyContinue
  if (-not $lan) { New-NetFirewallRule -DisplayName "ISOL-ALLOW-LAN" -Direction Outbound -RemoteAddress 192.168.142.0/24 -Action Allow -ErrorAction SilentlyContinue | Out-Null }
  Set-NetFirewallProfile -Profile Domain,Public,Private -OutboundAction Block -ErrorAction SilentlyContinue
  "FW-SET"
}
Get-NetAdapter -ErrorAction SilentlyContinue | ForEach-Object { Set-DnsClientServerAddress -InterfaceIndex $_.ifIndex -ServerAddresses 127.0.0.1 -ErrorAction SilentlyContinue }
Start-Sleep 1
$c=New-Object Net.Sockets.TcpClient; $r=$c.BeginConnect("8.8.8.8",53,$null,$null); $ok=$r.AsyncWaitHandle.WaitOne(4000)
if ($ok -and $c.Connected) { "OUT53=True" } else { "OUT53=False" }
$c.Close()
$c2=New-Object Net.Sockets.TcpClient; $r2=$c2.BeginConnect("192.168.142.1",445,$null,$null); $ok2=$r2.AsyncWaitHandle.WaitOne(3000)
if ($ok2 -and $c2.Connected) { "LANHOST=True" } else { "LANHOST=False" }
$c2.Close()
"DONE"
