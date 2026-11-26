$ErrorActionPreference = "Continue"
try {
  "STEP1"
  $gws = Get-NetRoute -DestinationPrefix 0.0.0.0/0 -ErrorAction SilentlyContinue
  "GWLIST=" + (($gws | ForEach-Object { $_.NextHop }) -join ",")
  foreach ($g in $gws) {
    "DEL-TRY=" + $g.NextHop
    $out = route delete 0.0.0.0 mask 0.0.0.0 $g.NextHop 2>&1
    "DEL-OUT=" + ($out | Out-String).Trim()
  }
  Get-NetAdapter -ErrorAction SilentlyContinue | ForEach-Object { Set-DnsClientServerAddress -InterfaceIndex $_.ifIndex -ServerAddresses 127.0.0.1 -ErrorAction SilentlyContinue }
  "AFTER-GW=" + ((Get-NetRoute -DestinationPrefix 0.0.0.0/0 -ErrorAction SilentlyContinue | Measure-Object).Count)
  "AFTER-DNS=" + ((Get-DnsClientServerAddress -AddressFamily IPv4 -ErrorAction SilentlyContinue | Where-Object {$_.ServerAddresses} | Measure-Object).Count)
  $c=New-Object Net.Sockets.TcpClient; $r=$c.BeginConnect("8.8.8.8",53,$null,$null); $ok=$r.AsyncWaitHandle.WaitOne(4000)
  if ($ok -and $c.Connected) { "OUT53=True" } else { "OUT53=False" }
  $c.Close()
} catch {
  "EXC=" + $_.Exception.Message
}
"DONE"
