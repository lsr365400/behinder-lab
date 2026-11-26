$jp = Get-Process java -ErrorAction SilentlyContinue
"JAVA=" + (($jp | ForEach-Object { $_.Id + ":" + [int]($_.WorkingSet64/1MB) + "MB" }) -join ",")
"PORT8080=" + ((Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count)
"JSPFILE=" + (Test-Path "C:\tomcat9\webapps\ROOT\f1_reflect_setattr.jsp")
$t = Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue | Select-Object -First 1
if ($t) { "LASTCONN=" + $t.State + " remote=" + $t.RemoteAddress }
