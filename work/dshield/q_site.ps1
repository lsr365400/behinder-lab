Import-Module WebAdministration -ErrorAction SilentlyContinue
Get-Website | ForEach-Object { "SITE=" + $_.Name + " ID=" + $_.id + " STATE=" + $_.state + " PHYS=" + $_.physicalPath + " BIND=" + ($_ .bindings.Collection | ForEach-Object { $_.bindingInformation }) }
foreach ($s in (Get-Website)) {
    $apps = Get-WebApplication -Site $s.Name -ErrorAction SilentlyContinue
    foreach ($a in $apps) { "APP=" + $s.Name + $a.path + " -> " + $a.PhysicalPath }
}
