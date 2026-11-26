$rf = "C:\inetpub\wwwroot\vmtest\aspx_a2_result.txt"
if (Test-Path $rf) { "RESULT=" + (Get-Content $rf -Raw).Trim() } else { "RESULT=NO-FILE" }
$u = Get-LocalUser -Name "t_360ashx2" -ErrorAction SilentlyContinue
"USER=" + ($(if ($u) { $u.Name } else { "NOT-FOUND-USER" }))
$members = Get-LocalGroupMember -Group "Administrators" -ErrorAction SilentlyContinue
$hit = $members | Where-Object { $_.Name -like "*t_360ashx2*" }
if ($hit) { "GROUP-HIT=" + $hit.Name + " [" + $hit.PrincipalSource + "]" } else { "GROUP-HIT=MISS" }
