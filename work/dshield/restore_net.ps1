# 恢复出站网络（用户指令：模拟现实生产环境）
route add 0.0.0.0 mask 0.0.0.0 192.168.142.2 | Out-Null
Get-NetAdapter -ErrorAction SilentlyContinue | ForEach-Object { Set-DnsClientServerAddress -InterfaceIndex $_.ifIndex -ServerAddresses @("223.5.5.5","114.114.114.114") -ErrorAction SilentlyContinue }
ipconfig /flushdns | Out-Null
Start-Sleep 2
"GW=" + ((Get-NetRoute -DestinationPrefix 0.0.0.0/0 -ErrorAction SilentlyContinue | ForEach-Object { $_.NextHop }) -join ",")
$c=New-Object Net.Sockets.TcpClient; $r=$c.BeginConnect("8.8.8.8",53,$null,$null); $ok=$r.AsyncWaitHandle.WaitOne(5000)
if ($ok -and $c.Connected) { "OUT53=True" } else { "OUT53=False" }
$c.Close()
try { $dns = Resolve-DnsName www.baidu.com -ErrorAction Stop | Select-Object -First 1; "DNS-RESOLVE=" + $dns.IPAddress } catch { "DNS-RESOLVE=FAIL" }
"DONE"
