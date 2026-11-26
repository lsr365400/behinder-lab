Expand-Archive -Path "C:\vt\php73.zip" -DestinationPath "C:\vt" -Force
$phpexe = "C:\vt\php7.3.4nts\php.exe"
"PHPEXE=" + (Test-Path $phpexe)
& $phpexe -r "echo 'COMCHECK='; var_dump(class_exists('COM'));"
$fw = Get-NetFirewallRule -DisplayName "PHP8085" -ErrorAction SilentlyContinue
if (-not $fw) { New-NetFirewallRule -DisplayName "PHP8085" -Direction Inbound -Protocol TCP -LocalPort 8085 -Action Allow -ErrorAction SilentlyContinue | Out-Null; "FW-CREATED" } else { "FW-EXISTS" }
Get-Process php -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep 1
$p = Start-Process -FilePath $phpexe -ArgumentList @("-S","0.0.0.0:8085","-t","C:\vt") -WorkingDirectory "C:\vt" -WindowStyle Hidden -PassThru -RedirectStandardOutput "C:\vt\srv.log" -RedirectStandardError "C:\vt\srv_err.log"
Start-Sleep 5
"PID=" + $p.Id
"ALIVE=" + (-not $p.HasExited)
"PORT8085=" + ((Get-NetTCPConnection -LocalPort 8085 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count)
