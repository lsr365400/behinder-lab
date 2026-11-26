$f = "C:\vt\a_round2_form.php"
if (Test-Path $f) {
    "EXISTS=True"
    "SIZE=" + (Get-Item $f).Length
    "MD5=" + (Get-FileHash $f -Algorithm MD5).Hash
} else { "EXISTS=False" }
