$rf = "C:\vt\adsi4_result.txt"
if (Test-Path $rf) { "RESULT=" + (Get-Content $rf -Raw).Trim() } else { "RESULT=NO-FILE" }
$u = Get-LocalUser -Name "t_jsp3" -ErrorAction SilentlyContinue
"USER=" + ($(if ($u) { $u.Name + " Enabled=" + $u.Enabled } else { "NOT-FOUND" }))
$hit = Get-LocalGroupMember -Group "Administrators" -ErrorAction SilentlyContinue | Where-Object { $_.Name -like "*t_jsp3*" }
if ($hit) { "GROUP-HIT=" + $hit.Name + " [" + $hit.PrincipalSource + "]" } else { "GROUP-HIT=MISS" }
