$t8080 = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
if ($t8080) { "TOMCAT8080=LISTEN PID=" + $t8080.OwningProcess + " NAME=" + (Get-Process -Id $t8080.OwningProcess -ErrorAction SilentlyContinue).ProcessName } else { "TOMCAT8080=NOT-LISTENING" }
$javap = Get-Process java -ErrorAction SilentlyContinue
"JAVA-PROCS=" + (($javap | ForEach-Object { $_.Id + ":" + [int]($_.WorkingSet64/1MB) + "MB" }) -join ",")
$i80 = Get-NetTCPConnection -LocalPort 80 -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
if ($i80) { "IIS80=LISTEN PID=" + $i80.OwningProcess + " NAME=" + (Get-Process -Id $i80.OwningProcess -ErrorAction SilentlyContinue).ProcessName } else { "IIS80=NOT-LISTENING" }
"JSPFILE=" + (Test-Path "C:\apache-tomcat-9.0.124\webapps\ROOT\f1_reflect_setattr.jsp")
"ASPXFILE=" + (Test-Path "C:\inetpub\wwwroot\vmtest\sample9_aspx_char_reflect.aspx")
