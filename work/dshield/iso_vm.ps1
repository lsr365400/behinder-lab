"BEFORE-GW=" + ((Get-NetRoute -DestinationPrefix 0.0.0.0/0 -ErrorAction SilentlyContinue | ForEach-Object {$_.NextHop}) -join ",")
Get-NetRoute -DestinationPrefix 0.0.0.0/0 -ErrorAction SilentlyContinue | ForEach-Object { route delete 0.0.0.0 mask 0.0.0.0 $_.NextHop | Out-Null }
Get-NetAdapter -ErrorAction SilentlyContinue | ForEach-Object { Set-DnsClientServerAddress -InterfaceIndex $_.ifIndex -ServerAddresses 127.0.0.1 -ErrorAction SilentlyContinue }
"AFTER-GW=" + ((Get-NetRoute -DestinationPrefix 0.0.0.0/0 -ErrorAction SilentlyContinue | Measure-Object).Count)
"AFTER-DNS=" + ((Get-DnsClientServerAddress -AddressFamily IPv4 -ErrorAction SilentlyContinue | Where-Object {$_.ServerAddresses} | Measure-Object).Count)
Restart-Service WinRM -ErrorAction SilentlyContinue
Start-Sleep 3
"WINRM=" + (Get-Service WinRM -ErrorAction SilentlyContinue).Status
$c=New-Object Net.Sockets.TcpClient; $r=$c.BeginConnect("8.8.8.8",53,$null,$null); $ok=$r.AsyncWaitHandle.WaitOne(4000)
if ($ok -and $c.Connected) { "OUT53=True" } else { "OUT53=False" }
$c.Close()
