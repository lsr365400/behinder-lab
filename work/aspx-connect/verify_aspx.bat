@echo off
powershell -NoProfile -Command "$u = Get-LocalUser -Name 't_aspx' -ErrorAction SilentlyContinue; 't_aspx exists: ' + [bool]$u; if ($u) { 'enabled: ' + $u.Enabled }; $m = Get-LocalGroupMember 'Administrators' | Where-Object { $_.Name -match 't_aspx' }; 't_aspx in admins: ' + [bool]$m" > C:\aspx_verify.txt 2>&1
echo === aspx_adduser_result.txt === >> C:\aspx_verify.txt
type C:\inetpub\wwwroot\vmtest\aspx_adduser_result.txt >> C:\aspx_verify.txt 2>&1
