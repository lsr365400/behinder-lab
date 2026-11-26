Get-Process php -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep 1
$p = Start-Process -FilePath "C:\phpstudy_pro\Extensions\php\php7.3.4nts\php.exe" -ArgumentList @("-S","0.0.0.0:8085","-t","C:\vt") -WorkingDirectory "C:\vt" -WindowStyle Hidden -PassThru -RedirectStandardOutput "C:\vt\srv.log" -RedirectStandardError "C:\vt\srv_err.log"
Start-Sleep 5
"PID=" + $p.Id
"ALIVE=" + (-not $p.HasExited)
"PORT8085=" + ((Get-NetTCPConnection -LocalPort 8085 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count)
Get-Content "C:\vt\srv.log" -ErrorAction SilentlyContinue | Select-Object -First 3
Get-Content "C:\vt\srv_err.log" -ErrorAction SilentlyContinue | Select-Object -First 3
