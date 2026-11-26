Add-Type -AssemblyName UIAutomationClient,UIAutomationTypes
$p = Get-Process D_Safe_Manage -ErrorAction SilentlyContinue
if (-not $p) { Write-Output "NOT-RUNNING"; exit }
$root = [System.Windows.Automation.AutomationElement]::RootElement
$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ProcessIdProperty, $p.Id)
$wins = $root.FindAll([System.Windows.Automation.TreeScope]::Children, $cond)
Write-Output ("WINDOWS: " + $wins.Count)
for ($i=0; $i -lt $wins.Count; $i++) {
  $w = $wins.Item($i)
  Write-Output ("[{0}] name=[{1}] class={2}" -f $i, $w.Current.Name, $w.Current.ClassName)
  $all = $w.FindAll([System.Windows.Automation.TreeScope]::Descendants, [System.Windows.Automation.Condition]::TrueCondition)
  Write-Output ("  desc=" + $all.Count)
  for ($j=0; $j -lt [Math]::Min($all.Count, 120); $j++) {
    $e = $all.Item($j)
    $n = $e.Current.Name
    $t = $e.Current.ControlType.ProgrammaticName -replace 'ControlType\.',''
    if ($n -and $n.Length -gt 0) { Write-Output ("  {0} | {1} | class={2}" -f $t, $n, $e.Current.ClassName) }
  }
}
