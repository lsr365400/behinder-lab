Expand-Archive -Path "C:\jre8.zip" -DestinationPath "C:\" -Force
"JRE-OK=" + (Test-Path "C:\jre8\bin\java.exe")
Expand-Archive -Path "C:\tomcat9.zip" -DestinationPath "C:\" -Force
"TC-OK=" + (Test-Path "C:\tomcat9\bin\bootstrap.jar")
"ROOT-OK=" + (Test-Path "C:\tomcat9\webapps\ROOT")
Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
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
) -WorkingDirectory "C:\tomcat9" -WindowStyle Hidden -PassThru -RedirectStandardOutput "C:\tomcat9\logs\stdout_run.log" -RedirectStandardError "C:\tomcat9\logs\stderr_run.log"
$up = $false
for ($i=0; $i -lt 15; $i++) {
  Start-Sleep 5
  if ((Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue | Measure-Object).Count -gt 0) { $up = $true; break }
}
"PID=" + $p.Id
"PORT8080=" + $(if ($up) { "LISTEN" } else { "NOT-LISTENING" })
if (-not $up) { Get-Content "C:\tomcat9\logs\stderr_run.log" -Tail 6 -ErrorAction SilentlyContinue }
