$hits = @()
foreach ($root in @("C:\", "D:\")) {
    if (Test-Path $root) {
        $hits += Get-ChildItem $root -Filter "php.exe" -Recurse -Depth 3 -ErrorAction SilentlyContinue | Select-Object -First 5 -ExpandProperty FullName
    }
}
"FOUND:"
$hits | ForEach-Object { "  " + $_ }
