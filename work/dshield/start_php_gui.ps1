$php = "C:\phpstudy_pro\Extensions\php\php7.3.4nts\php.exe"
$fw = Get-NetFirewallRule -DisplayName "PHP8085" -ErrorAction SilentlyContinue
if (-not $fw) { New-NetFirewallRule -DisplayName "PHP8085" -Direction Inbound -Protocol TCP -LocalPort 8085 -Action Allow -ErrorAction SilentlyContinue | Out-Null; "FW-CREATED" } else { "FW-EXISTS" }
Get-Process php -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
Start-Sleep 1
$p = Start-Process -FilePath $php -ArgumentList @("-S","0.0.0.0:8085","-t","C:\phpstudy_pro\WWW\vmtest","-d","display_errors=0","-d","display_startup_errors=0","-d","log_errors=0") -WorkingDirectory "C:\phpstudy_pro\WWW\vmtest" -WindowStyle Hidden -PassThru -RedirectStandardOutput "C:\vt\srv_php.log" -RedirectStandardError "C:\vt\srv_php_err.log"
Start-Sleep 4
"PID=" + $p.Id
"PORT8085=" + ((Get-NetTCPConnection -LocalPort 8085 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count)
"FILES=" + ((Get-ChildItem "C:\phpstudy_pro\WWW\vmtest" -Filter "*.php" -ErrorAction SilentlyContinue | ForEach-Object { $_.Name }) -join ",")
