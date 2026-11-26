Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
Start-Sleep 1
Remove-Item "C:\tomcat9\work\Catalina" -Recurse -Force -ErrorAction SilentlyContinue
$p = Start-Process -FilePath "C:\jre8\bin\java.exe" -ArgumentList @(
  "-Dcatalina.home=C:\tomcat9",
  "-Dcatalina.base=C:\tomcat9",
  "-Djava.io.tmpdir=C:\tomcat9\temp",
  "-Djava.util.logging.manager=org.apache.juli.ClassLoaderLogManager",
  "-Djava.util.logging.config.file=C:\tomcat9\conf\logging.properties",
  "-Dfile.encoding=UTF-8",
  "-cp","C:\tomcat9\bin\bootstrap.jar;C:\tomcat9\bin\tomcat-juli.jar",
  "org.apache.catalina.startup.Bootstrap","start"
) -WorkingDirectory "C:\tomcat9" -WindowStyle Hidden -PassThru -RedirectStandardOutput "C:\tomcat9\logs\stdout_run3.log" -RedirectStandardError "C:\tomcat9\logs\stderr_run3.log"
$up = $false
for ($i=0; $i -lt 12; $i++) {
  Start-Sleep 5
  if ((Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count -gt 0) { $up = $true; break }
}
"PID=" + $p.Id
"PORT8080=" + $(if ($up) { "LISTEN" } else { "NOT-LISTENING" })
