Add-Type -AssemblyName UIAutomationClient,UIAutomationTypes
$p = Get-Process javaw
$root = [System.Windows.Automation.AutomationElement]::RootElement
$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ProcessIdProperty, $p.Id)
$win = $root.FindFirst([System.Windows.Automation.TreeScope]::Children, $cond)
if ($win -eq $null) { Write-Output "NO WINDOW"; exit }
Write-Output ("WINDOW: " + $win.Current.Name)
$all = $win.FindAll([System.Windows.Automation.TreeScope]::Descendants, [System.Windows.Automation.Condition]::TrueCondition)
Write-Output ("DESCENDANTS: " + $all.Count)
for ($i=0; $i -lt [Math]::Min($all.Count, 80); $i++) {
  $e = $all.Item($i)
  Write-Output ("{0} | {1} | {2}" -f $e.Current.ControlType.ProgrammaticName, $e.Current.Name, $e.Current.AutomationId)
}
