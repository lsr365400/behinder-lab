$procs = Get-Process php -ErrorAction SilentlyContinue
"PHPCOUNT=" + ($procs | Measure-Object).Count
foreach ($p in $procs) { "PHP=" + $p.Id + " WS=" + [int]($p.WorkingSet64/1KB) + "KB" }
"PORT8085=" + ((Get-NetTCPConnection -LocalPort 8085 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count)
