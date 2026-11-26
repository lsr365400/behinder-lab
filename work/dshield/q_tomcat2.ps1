"=== stdout tail ==="
Get-Content "C:\tomcat9\logs\stdout_run.log" -Tail 12 -ErrorAction SilentlyContinue
"=== stderr tail ==="
Get-Content "C:\tomcat9\logs\stderr_run.log" -Tail 12 -ErrorAction SilentlyContinue
"=== catalina log tail ==="
Get-ChildItem "C:\tomcat9\logs" -Filter "catalina*.log" -ErrorAction SilentlyContinue | Sort-Object LastWriteTime -Descending | Select-Object -First 1 | ForEach-Object { $_.Name; Get-Content $_.FullName -Tail 12 }
"=== ISO count ==="
$items = Get-ChildItem "C:\`$360Section" -Recurse -File -ErrorAction SilentlyContinue
"ISO-FILES=" + ($items | Measure-Object).Count
"=== work class ==="
"WORKF1=" + (Test-Path "C:\tomcat9\work\Catalina\localhost\_\org\apache\jsp\f1_005freflect_005fsetattr_jsp.class")
"=== payload results ==="
Get-ChildItem "C:\vt" -Filter "*result*.txt" -ErrorAction SilentlyContinue | ForEach-Object { $_.Name }
