$phpdir = "C:\vt\php7.3.4nts"
$ini = "$phpdir\php.ini"
"EXTDLL=" + (Test-Path "$phpdir\ext\php_com_dotnet.dll")
$c = Get-Content $ini -Raw -ErrorAction SilentlyContinue
if (-not $c) { $c = "" }
if ($c -match ";\s*extension=php_com_dotnet") { $c = $c -replace ";\s*extension=php_com_dotnet", "extension=php_com_dotnet" }
if ($c -notmatch "extension=php_com_dotnet") { $c += "`r`nextension=php_com_dotnet.dll`r`n" }
$c = $c -replace 'extension_dir\s*=\s*"[^"]*"', 'extension_dir = "C:\vt\php7.3.4nts\ext"'
Set-Content $ini $c -Encoding ASCII
"INI-FIXED"
& "$phpdir\php.exe" -r "echo 'COMCHECK2='; var_dump(class_exists('COM'));"
Get-Process php -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep 1
$p = Start-Process -FilePath "$phpdir\php.exe" -ArgumentList @("-S","0.0.0.0:8085","-t","C:\vt") -WorkingDirectory "C:\vt" -WindowStyle Hidden -PassThru -RedirectStandardOutput "C:\vt\srv.log" -RedirectStandardError "C:\vt\srv_err.log"
Start-Sleep 4
"PID=" + $p.Id
"PORT8085=" + ((Get-NetTCPConnection -LocalPort 8085 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count)
