if (Test-Path "C:\jdk8u512-b09-jre") { Rename-Item "C:\jdk8u512-b09-jre" "jre8" -Force -ErrorAction SilentlyContinue }
if (Test-Path "C:\apache-tomcat-9.0.124") { Rename-Item "C:\apache-tomcat-9.0.124" "tomcat9" -Force -ErrorAction SilentlyContinue }
"JRE=" + (Test-Path "C:\jre8\bin\java.exe")
"TC=" + (Test-Path "C:\tomcat9\bin\bootstrap.jar")
"ROOT=" + (Test-Path "C:\tomcat9\webapps\ROOT")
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
