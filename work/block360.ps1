$root = 'C:\Program Files (x86)\360\360safe'
$roots = @('C:\Program Files (x86)\360\360safe', 'C:\Program Files\360\360safe')
$n = 0
foreach ($r in $roots) {
    if (Test-Path $r) {
        Get-ChildItem $r -Recurse -Filter '*.exe' -ErrorAction SilentlyContinue | ForEach-Object {
            netsh advfirewall firewall add rule name=("BLK360_" + $_.Name) dir=out program=$_.FullName action=block | Out-Null
            $n++
        }
    }
}
"BLOCKED-EXES=" + $n
Get-ChildItem $roots[0] -ErrorAction SilentlyContinue | Select-Object -First 5 -ExpandProperty Name
