Add-Type -AssemblyName UIAutomationClient,UIAutomationTypes
$procId = (Get-Process javaw).Id
$root = [System.Windows.Automation.AutomationElement]::RootElement
$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ProcessIdProperty, $procId)
$wins = $root.FindAll([System.Windows.Automation.TreeScope]::Children, $cond)
$w = $null
for ($i=0; $i -lt $wins.Count; $i++) { if ($wins.Item($i).Current.Name -eq "免杀Webshell生成") { $w = $wins.Item($i) } }
if ($w -eq $null) { Write-Output "NO FS WINDOW"; exit }
$all = $w.FindAll([System.Windows.Automation.TreeScope]::Descendants, [System.Windows.Automation.Condition]::TrueCondition)
Write-Output ("DESC: " + $all.Count)
for ($j=0; $j -lt $all.Count; $j++) {
  $e = $all.Item($j)
  $n = $e.Current.Name
  $t = $e.Current.ControlType.ProgrammaticName -replace 'ControlType\.',''
  if ($n -and $n.Length -gt 0) { Write-Output ("{0} | [{1}] | off={2}" -f $t, $n, $e.Current.IsOffscreen) }
}
