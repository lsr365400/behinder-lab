$cands = @()
foreach ($base in @("C:\phpstudy_pro\Extensions\php", "C:\kaba_runtime", "C:\runtime", "C:\Apache24")) {
    if (Test-Path $base) { "BASE=" + $base }
}
$phpdirs = Get-ChildItem "C:\phpstudy_pro\Extensions\php" -Directory -ErrorAction SilentlyContinue
"PHPDIRS=" + (($phpdirs | ForEach-Object { $_.Name }) -join ",")
$phpexe = $null
foreach ($d in $phpdirs) {
    $p = $d.FullName + "\php.exe"
    if (Test-Path $p) { $phpexe = $p; break }
}
if (-not $phpexe) {
    $g = Get-ChildItem "C:\kaba_runtime" -Recurse -Filter "php.exe" -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($g) { $phpexe = $g.FullName }
}
"PHPEXE=" + $(if ($phpexe) { $phpexe } else { "NOT-FOUND" })
if ($phpexe) {
    & $phpexe -r "echo 'COMCHECK='; var_dump(class_exists('COM'));"
}
