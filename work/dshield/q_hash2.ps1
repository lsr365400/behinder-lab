$f = "C:\inetpub\wwwroot\vmtest\b_round2_pure.ashx"
if (Test-Path $f) {
    "EXISTS=True"
    "SIZE=" + (Get-Item $f).Length
    "MD5=" + (Get-FileHash $f -Algorithm MD5).Hash
} else { "EXISTS=False" }
