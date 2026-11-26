# 1) 隔离先行
try {
  Get-NetRoute -DestinationPrefix 0.0.0.0/0 -ErrorAction SilentlyContinue | Remove-NetRoute -Confirm:$false -ErrorAction SilentlyContinue
  Start-Sleep 2
} catch { }
"GW-AFTER=" + ((Get-NetRoute -DestinationPrefix 0.0.0.0/0 -ErrorAction SilentlyContinue | Measure-Object).Count)
$gw = (Get-NetRoute -DestinationPrefix 0.0.0.0/0 -ErrorAction SilentlyContinue | Measure-Object).Count
if ($gw -gt 0) {
  $lan = Get-NetFirewallRule -DisplayName "ISOL-ALLOW-LAN" -ErrorAction SilentlyContinue
  if (-not $lan) { New-NetFirewallRule -DisplayName "ISOL-ALLOW-LAN" -Direction Outbound -RemoteAddress 192.168.142.0/24 -Action Allow -ErrorAction SilentlyContinue | Out-Null }
  Set-NetFirewallProfile -Profile Domain,Public,Private -OutboundAction Block -ErrorAction SilentlyContinue
  "FW-FALLBACK-SET"
}
Get-NetAdapter -ErrorAction SilentlyContinue | ForEach-Object { Set-DnsClientServerAddress -InterfaceIndex $_.ifIndex -ServerAddresses 127.0.0.1 -ErrorAction SilentlyContinue }
$c=New-Object Net.Sockets.TcpClient; $r=$c.BeginConnect("8.8.8.8",53,$null,$null); $ok=$r.AsyncWaitHandle.WaitOne(4000)
if ($ok -and $c.Connected) { "OUT53=True" } else { "OUT53=False" }
$c.Close()

# 2) 防火墙 8080 入站
$fw = Get-NetFirewallRule -DisplayName "Tomcat8080" -ErrorAction SilentlyContinue
if (-not $fw) { New-NetFirewallRule -DisplayName "Tomcat8080" -Direction Inbound -Protocol TCP -LocalPort 8080 -Action Allow -ErrorAction SilentlyContinue | Out-Null; "FW8080-CREATED" } else { "FW8080-EXISTS" }

# 3) 启动 Tomcat（Bootstrap start）
$java = "C:\jre8\bin\java.exe"
if (-not (Test-Path $java)) { $java = "C:\jre8x\bin\java.exe" }
"JAVA=" + $java + " EXISTS=" + (Test-Path $java)
Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
Start-Sleep 1
$p = Start-Process -FilePath $java -ArgumentList @(
  "-Dcatalina.home=C:\tomcat9",
  "-Dcatalina.base=C:\tomcat9",
  "-Djava.io.tmpdir=C:\tomcat9\temp",
  "-Djava.util.logging.manager=org.apache.juli.ClassLoaderLogManager",
  "-Djava.util.logging.config.file=C:\tomcat9\conf\logging.properties",
  "-Dfile.encoding=UTF-8",
  "-cp","C:\tomcat9\bin\bootstrap.jar;C:\tomcat9\bin\tomcat-juli.jar",
  "org.apache.catalina.startup.Bootstrap","start"
) -WorkingDirectory "C:\tomcat9" -WindowStyle Hidden -PassThru -RedirectStandardOutput "C:\tomcat9\logs\stdout_run.log" -RedirectStandardError "C:\tomcat9\logs\stderr_run.log"
"TPID=" + $p.Id

# 4) 轮询 8080
$up = $false
for ($i=0; $i -lt 12; $i++) {
  Start-Sleep 5
  $n = (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count
  if ($n -gt 0) { $up = $true; break }
}
"PORT8080=" + $(if ($up) { "LISTEN (waited " + (($i+1)*5) + "s)" } else { "NOT-LISTENING after 60s" })
if (-not $up) {
  Get-Content "C:\tomcat9\logs\stderr_run.log" -ErrorAction SilentlyContinue | Select-Object -First 5
  Get-Content "C:\tomcat9\logs\stdout_run.log" -ErrorAction SilentlyContinue | Select-Object -Last 8
}
