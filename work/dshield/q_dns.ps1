try {
  $r = Resolve-DnsName www.baidu.com -Type A -ErrorAction Stop
  "DNS-OK=" + (($r | Where-Object { $_.IPAddress } | ForEach-Object { $_.IPAddress }) -join ",")
} catch { "DNS-FAIL=" + $_.Exception.Message }
try {
  $r2 = [Net.Dns]::GetHostAddresses("update.360safe.com")
  "DNS-360=" + (($r2 | ForEach-Object { $_.IPAddressToString }) -join ",")
} catch { "DNS-360=FAIL" }
"DONE"
