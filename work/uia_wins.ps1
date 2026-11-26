Add-Type -AssemblyName UIAutomationClient,UIAutomationTypes
$procId = (Get-Process javaw).Id
$root = [System.Windows.Automation.AutomationElement]::RootElement
$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ProcessIdProperty, $procId)
$wins = $root.FindAll([System.Windows.Automation.TreeScope]::Children, $cond)
Write-Output ("WINDOWS: " + $wins.Count)
for ($i=0; $i -lt $wins.Count; $i++) {
  $w = $wins.Item($i)
  Write-Output ("[{0}] name=[{1}] off={2} rect={3}" -f $i, $w.Current.Name, $w.Current.IsOffscreen, $w.Current.BoundingRectangle)
}
