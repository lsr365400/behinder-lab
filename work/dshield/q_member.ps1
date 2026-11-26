$u = Get-LocalUser -Name "t_360a2" -ErrorAction SilentlyContinue
"USER=" + ($(if ($u) { $u.Name + " Enabled=" + $u.Enabled } else { "NOT-FOUND" }))
$members = Get-LocalGroupMember -Group "Administrators" -ErrorAction SilentlyContinue
"MEMBERS:"
$members | ForEach-Object { "  " + $_.Name + " [" + $_.PrincipalSource + "]" }
