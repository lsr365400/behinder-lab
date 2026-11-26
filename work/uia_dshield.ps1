Add-Type -AssemblyName UIAutomationClient,UIAutomationTypes
$proc2 = Get-Process D_Safe_Manage -ErrorAction SilentlyContinue
if (-not $proc2) { Write-Output "NOT RUNNING"; exit }
$root = [System.Windows.Automation.AutomationElement]::RootElement
$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ProcessIdProperty, $proc2.Id)
$wins = $root.FindAll([System.Windows.Automation.TreeScope]::Children, $cond)
Write-Output ("WINDOWS: " + $wins.Count)
for ($i=0; $i -lt $wins.Count; $i++) {
  $w = $wins.Item($i)
  Write-Output ("[{0}] name=[{1}] class={2}" -f $i, $w.Current.Name, $w.Current.ClassName)
  $all = $w.FindAll([System.Windows.Automation.TreeScope]::Descendants, [System.Windows.Automation.Condition]::TrueCondition)
  Write-Output ("  descendants: " + $all.Count)
  for ($j=0; $j -lt [Math]::Min($all.Count, 150); $j++) {
    $e = $all.Item($j)
    $n = $e.Current.Name
    $t = $e.Current.ControlType.ProgrammaticName -replace 'ControlType\.',''
    if ($n -and $n.Length -gt 0) { Write-Output ("  {0} | [{1}]" -f $t, $n) }
  }
}
