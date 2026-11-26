"W3SVC=" + (Get-Service W3SVC -ErrorAction SilentlyContinue).Status
"PORT80=" + ((Get-NetTCPConnection -LocalPort 80 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count)
$pool = Test-Path "C:\inetpub\wwwroot\web.config"
"WEBCONFIG=" + $pool
$vdir = Get-WebApplication -ErrorAction SilentlyContinue | Select-Object -First 3
"APPS=" + (($vdir | ForEach-Object { $_.path }) -join ",")
