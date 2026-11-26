$u = Get-LocalUser -Name 't_aspx' -ErrorAction SilentlyContinue
Write-Output ('t_aspx exists: ' + [bool]$u)
if ($u) { Write-Output ('enabled: ' + $u.Enabled) }
$m = Get-LocalGroupMember 'Administrators' -ErrorAction SilentlyContinue | Where-Object { $_.Name -match 't_aspx' }
Write-Output ('t_aspx in admins: ' + [bool]$m)
$res = Get-Content 'C:\inetpub\wwwroot\vmtest\aspx_adduser_result.txt' -ErrorAction SilentlyContinue
Write-Output ('payload result: ' + $res)
