$phpdirs = Get-ChildItem "C:\phpstudy_pro\Extensions\php" -Directory -ErrorAction SilentlyContinue
"PHPDIRS=" + (($phpdirs | ForEach-Object { $_.Name }) -join ",")
$phpexe = "C:\phpstudy_pro\Extensions\php\php7.3.4nts\php.exe"
if (-not (Test-Path $phpexe)) {
    $first = $phpdirs | Select-Object -First 1
    if ($first) { $phpexe = $first.FullName + "\php.exe" }
}
"PHPEXE=" + $phpexe + " EXISTS=" + (Test-Path $phpexe)
$fw = Get-NetFirewallRule -DisplayName "PHP8085" -ErrorAction SilentlyContinue
if (-not $fw) { New-NetFirewallRule -DisplayName "PHP8085" -Direction Inbound -Protocol TCP -LocalPort 8085 -Action Allow -ErrorAction SilentlyContinue | Out-Null; "FW-CREATED" } else { "FW-EXISTS" }
Get-Process php -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep 1
$p = Start-Process -FilePath $phpexe -ArgumentList @("-S","0.0.0.0:8085","-t","C:\vt") -WorkingDirectory "C:\vt" -WindowStyle Hidden -PassThru -RedirectStandardOutput "C:\vt\srv.log" -RedirectStandardError "C:\vt\srv_err.log"
Start-Sleep 5
"PID=" + $p.Id
"ALIVE=" + (-not $p.HasExited)
"PORT8085=" + ((Get-NetTCPConnection -LocalPort 8085 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count)
